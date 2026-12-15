package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import static gregtech.api.util.RelativeDirection.*;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.capability.IEnergyContainer;
import gregtech.api.capability.impl.EnergyContainerList;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.util.GTUtility;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.BlockComputerCasing;
import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;
import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;
import ricky.ceu.gtvoidtech.api.render.VTTextures;

public class VTQuantumComputer extends MultiblockWithDisplayBase {

    private IEnergyContainer energyContainer;
    private List<IQubitContainer> qubitOutputs;
    private boolean isWorking;
    private long currentQubitPerTick;
    private long currentEuPerTick;

    public VTQuantumComputer(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderMetaTileEntity(codechicken.lib.render.CCRenderState renderState,
                                     codechicken.lib.vec.Matrix4 translation,
                                     codechicken.lib.render.pipeline.IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        this.getFrontOverlay().renderOrientedState(
                renderState,
                translation,
                pipeline,
                getFrontFacing(),
                this.isActive(),
                this.isWorking
        );
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTQuantumComputer(metaTileEntityId);
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.energyContainer = new EnergyContainerList(getAbilities(MultiblockAbility.INPUT_ENERGY));
        this.qubitOutputs = getAbilities(VTMultiblockAbility.OUTPUT_QUBIT);
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.energyContainer = null;
        this.qubitOutputs = null;
        this.isWorking = false;
        this.currentQubitPerTick = 0;
        this.currentEuPerTick = 0;
    }

    @Override
    protected void updateFormedValid() {
        if (getWorld().isRemote) return;

        if (energyContainer == null || qubitOutputs == null || qubitOutputs.isEmpty()) {
            setWorking(false);
            return;
        }

        // Определяем тир по входному напряжению (минимум LuV = тир 6)
        int tier = GTUtility.getTierByVoltage(energyContainer.getInputVoltage());
        if (tier < GTValues.LuV) {
            setWorking(false);
            return;
        }

        // Генерация Qubit/t по тирам (LuV = 16, ZPM = 64, UV = 256, UHV = 1024, UEV+ = 4096)
        long generatedQubits = 16L << ((tier - GTValues.LuV) * 2);
        long euCost = GTValues.VA[tier];

        // Проверяем, есть ли свободное место хотя бы в одном Qubit Output Hatch
        long freeSpace = 0;
        for (IQubitContainer out : qubitOutputs) {
            freeSpace += (out.getQubitCapacity() - out.getQubitStored());
        }

        if (freeSpace <= 0 || energyContainer.getEnergyStored() < euCost) {
            setWorking(false);
            return;
        }

        // Потребляем энергию и распределяем кубиты по выходным люкам
        energyContainer.removeEnergy(euCost);
        long remaining = generatedQubits;
        for (IQubitContainer out : qubitOutputs) {
            if (remaining <= 0) break;
            long toPush = Math.min(remaining, out.getQubitPerTick());
            long accepted = out.addQubit(toPush);
            remaining -= accepted;
        }

        this.currentQubitPerTick = generatedQubits - remaining;
        this.currentEuPerTick = euCost;
        setWorking(true);
    }

    private void setWorking(boolean working) {
        if (this.isWorking != working) {
            this.isWorking = working;
            if (!working) {
                this.currentQubitPerTick = 0;
                this.currentEuPerTick = 0;
            }
            writeCustomData(100, buf -> buf.writeBoolean(this.isWorking));
            markDirty();
        }
    }

    @Override
    public void receiveCustomData(int dataId, net.minecraft.network.PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == 100) {
            this.isWorking = buf.readBoolean();
            scheduleRenderUpdate();
        }
    }

    @Override
    public void writeInitialSyncData(net.minecraft.network.PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeBoolean(this.isWorking);
    }

    @Override
    public void receiveInitialSyncData(net.minecraft.network.PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        this.isWorking = buf.readBoolean();
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        // Классический куб 3x3x3 из Gregicality Legacy со скриншота
        return FactoryBlockPattern.start(RIGHT, FRONT, UP)
                .aisle("XSX", "XXX", "XXX")
                .aisle("XXX", "XCX", "XXX")
                .aisle("XXX", "XXX", "XXX")
                .where('S', selfPredicate())
                .where('C', states(getCoreState()))
                .where('X', states(getCasingState()).setMinGlobalLimited(18)
                        .or(abilities(MultiblockAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                        .or(abilities(VTMultiblockAbility.OUTPUT_QUBIT).setMinGlobalLimited(1).setMaxGlobalLimited(4))
                        .or(abilities(MultiblockAbility.MAINTENANCE_HATCH).setExactLimit(1)))
                .build();
    }

    protected IBlockState getCasingState() {
        return MetaBlocks.COMPUTER_CASING.getState(BlockComputerCasing.CasingType.COMPUTER_CASING);
    }

    protected IBlockState getCoreState() {
        return MetaBlocks.COMPUTER_CASING.getState(BlockComputerCasing.CasingType.ADVANCED_COMPUTER_CASING);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.COMPUTER_CASING;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected @NotNull ICubeRenderer getFrontOverlay() {
        return VTTextures.QUANTUM_PC_OVERLAY;
    }

    @Override
    public boolean isActive() {
        return super.isActive() && this.isWorking;
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (isStructureFormed()) {
            if (isWorking) {
                textList.add(new TextComponentTranslation("gtvoidtech.machine.quantum_computer.status.active")
                        .setStyle(new Style().setColor(TextFormatting.GREEN)));
                textList.add(new TextComponentTranslation("gtvoidtech.machine.quantum_computer.generation", currentQubitPerTick)
                        .setStyle(new Style().setColor(TextFormatting.AQUA)));
                textList.add(new TextComponentTranslation("gtvoidtech.machine.quantum_computer.eu_usage", currentEuPerTick)
                        .setStyle(new Style().setColor(TextFormatting.YELLOW)));
            } else {
                textList.add(new TextComponentTranslation("gtvoidtech.machine.quantum_computer.status.idle")
                        .setStyle(new Style().setColor(TextFormatting.GRAY)));
            }
        }
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip, boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.quantum_computer.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.quantum_computer.tooltip.2"));
    }
}
