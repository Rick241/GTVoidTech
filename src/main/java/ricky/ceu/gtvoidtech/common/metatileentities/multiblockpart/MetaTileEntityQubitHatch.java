package ricky.ceu.gtvoidtech.common.metatileentities.multiblockpart;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.gui.ModularUI;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityMultiblockPart;
import gregtech.common.pipelike.optical.tile.TileEntityOpticalPipe;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;
import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;
import ricky.ceu.gtvoidtech.api.capability.VTCapabilities;
import ricky.ceu.gtvoidtech.api.capability.impl.QubitContainerHandler;
import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;

public class MetaTileEntityQubitHatch extends MetaTileEntityMultiblockPart
                                      implements IMultiblockAbilityPart<IQubitContainer> {

    private final QubitContainerHandler qubitContainer;
    private final boolean isOutput;
    private final int qubitAmpere;

    public MetaTileEntityQubitHatch(ResourceLocation metaTileEntityId, int tier, int qubitAmpere, boolean isOutput) {
        super(metaTileEntityId, tier);
        this.isOutput = isOutput;
        this.qubitAmpere = qubitAmpere;
        long maxQubitPerTick = qubitAmpere;
        long maxCapacity = maxQubitPerTick * 64L;
        this.qubitContainer = new QubitContainerHandler(this, maxCapacity, maxQubitPerTick, isOutput);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new MetaTileEntityQubitHatch(metaTileEntityId, getTier(), qubitAmpere, isOutput);
    }

    @Override
    public void update() {
        super.update();
        if (!getWorld().isRemote && isOutput && qubitContainer.getQubitStored() > 0) {
            pushQubits();
        }
    }

    private void pushQubits() {
        long available = Math.min(qubitContainer.getQubitStored(), qubitContainer.getQubitPerTick());
        if (available <= 0) return;

        EnumFacing front = getFrontFacing();
        BlockPos targetPos = getPos().offset(front);
        TileEntity te = getWorld().getTileEntity(targetPos);

        // 1. Прямая стыковка Output Hatch -> Input Hatch
        if (te != null && te.hasCapability(VTCapabilities.CAPABILITY_QUBIT, front.getOpposite())) {
            IQubitContainer target = te.getCapability(VTCapabilities.CAPABILITY_QUBIT, front.getOpposite());
            if (target != null && !target.isOutput()) {
                long accepted = target.addQubit(available);
                if (accepted > 0) {
                    qubitContainer.removeQubit(accepted);
                }
            }
            return;
        }

        // 2. Передача по собственным Квантовым трубам (TileEntityQubitPipe) с ограничением пропускной способности
        if (te instanceof ricky.ceu.gtvoidtech.common.pipelike.qubit.TileEntityQubitPipe) {
            QubitRouteResult route = findTargetAcrossQubitPipe(targetPos, front.getOpposite(), available,
                    new HashSet<>(), 0);
            if (route != null && route.target != null && !route.target.isOutput() && route.bottleneckLimit > 0) {
                long accepted = route.target.addQubit(route.bottleneckLimit);
                if (accepted > 0) {
                    qubitContainer.removeQubit(accepted);
                }
            }
        }
    }

    private @Nullable QubitRouteResult findTargetAcrossQubitPipe(BlockPos pipePos, EnumFacing fromSide,
                                                                 long currentLimit, Set<BlockPos> visited, int depth) {
        if (depth > 64 || !visited.add(pipePos)) return null;

        TileEntity te = getWorld().getTileEntity(pipePos);
        if (!(te instanceof ricky.ceu.gtvoidtech.common.pipelike.qubit.TileEntityQubitPipe)) return null;

        ricky.ceu.gtvoidtech.common.pipelike.qubit.TileEntityQubitPipe pipe = (ricky.ceu.gtvoidtech.common.pipelike.qubit.TileEntityQubitPipe) te;

        // Если труба перекрыта кавером или отключена гаечным ключом со стороны входа — прерываем путь
        if (!pipe.isConnected(fromSide)) return null;

        long nextLimit = Math.min(currentLimit, pipe.getMaxQubitPerTick());
        if (nextLimit <= 0) return null;

        for (EnumFacing side : EnumFacing.VALUES) {
            if (side == fromSide || !pipe.isConnected(side)) continue;

            BlockPos nextPos = pipePos.offset(side);
            TileEntity nextTe = getWorld().getTileEntity(nextPos);
            if (nextTe == null) continue;

            if (nextTe.hasCapability(VTCapabilities.CAPABILITY_QUBIT, side.getOpposite())) {
                IQubitContainer container = nextTe.getCapability(VTCapabilities.CAPABILITY_QUBIT, side.getOpposite());
                if (container != null && !container.isOutput()) {
                    return new QubitRouteResult(container, nextLimit);
                }
            } else if (nextTe instanceof ricky.ceu.gtvoidtech.common.pipelike.qubit.TileEntityQubitPipe) {
                QubitRouteResult found = findTargetAcrossQubitPipe(nextPos, side.getOpposite(), nextLimit, visited,
                        depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static class QubitRouteResult {

        final IQubitContainer target;
        final long bottleneckLimit;

        QubitRouteResult(IQubitContainer target, long bottleneckLimit) {
            this.target = target;
            this.bottleneckLimit = bottleneckLimit;
        }
    }

    private @Nullable IQubitContainer findTargetAcrossOpticalPipe(BlockPos pipePos, EnumFacing fromSide,
                                                                  Set<BlockPos> visited, int depth) {
        if (depth > 64 || !visited.add(pipePos)) return null;

        TileEntity pipeTe = getWorld().getTileEntity(pipePos);
        if (!(pipeTe instanceof TileEntityOpticalPipe)) return null;

        for (EnumFacing side : EnumFacing.VALUES) {
            if (side == fromSide) continue;
            BlockPos nextPos = pipePos.offset(side);
            TileEntity nextTe = getWorld().getTileEntity(nextPos);
            if (nextTe == null) continue;

            if (nextTe.hasCapability(VTCapabilities.CAPABILITY_QUBIT, side.getOpposite())) {
                IQubitContainer container = nextTe.getCapability(VTCapabilities.CAPABILITY_QUBIT, side.getOpposite());
                if (container != null && !container.isOutput()) {
                    return container;
                }
            } else if (nextTe instanceof TileEntityOpticalPipe) {
                IQubitContainer found = findTargetAcrossOpticalPipe(nextPos, side.getOpposite(), visited, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderMetaTileEntity(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        if (shouldRenderOverlay()) {
            Textures.OPTICAL_DATA_ACCESS_HATCH.renderSided(getFrontFacing(), renderState, translation, pipeline);
        }
    }

    @Override
    protected ModularUI createUI(EntityPlayer entityPlayer) {
        return null;
    }

    @Override
    protected boolean openGUIOnRightClick() {
        return false;
    }

    @Override
    public MultiblockAbility<IQubitContainer> getAbility() {
        return isOutput ? VTMultiblockAbility.OUTPUT_QUBIT : VTMultiblockAbility.INPUT_QUBIT;
    }

    @Override
    public void registerAbilities(List<IQubitContainer> abilityList) {
        abilityList.add(this.qubitContainer);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World player, @NotNull List<String> tooltip,
                               boolean advanced) {
        if (isOutput) {
            tooltip.add(I18n.format("gtvoidtech.machine.qubit_hatch.output.tooltip"));
            tooltip.add(I18n.format("gregtech.universal.tooltip.voltage_out", 1, GTValues.VNF[GTValues.ULV]));
            tooltip.add(I18n.format("gregtech.universal.tooltip.amperage_out_till", qubitAmpere));
        } else {
            tooltip.add(I18n.format("gtvoidtech.machine.qubit_hatch.input.tooltip"));
            tooltip.add(I18n.format("gregtech.universal.tooltip.voltage_in", 1, GTValues.VNF[GTValues.ULV]));
            tooltip.add(I18n.format("gregtech.universal.tooltip.amperage_in_till", qubitAmpere));
        }
        tooltip.add(I18n.format("gtvoidtech.machine.qubit_hatch.throughput", qubitAmpere));
    }
}
