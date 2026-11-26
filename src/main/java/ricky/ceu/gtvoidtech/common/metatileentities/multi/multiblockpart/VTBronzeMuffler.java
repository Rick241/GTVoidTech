package ricky.ceu.gtvoidtech.common.metatileentities.multi.multiblockpart;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;

import gregtech.api.capability.IMufflerHatch;
import gregtech.api.gui.ModularUI;
import gregtech.api.metatileentity.ITieredMetaTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockAbilityPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.util.GTUtility;
import gregtech.client.particle.VanillaParticleEffects;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.client.utils.TooltipHelper;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityMultiblockPart;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.api.util.VTDataCodes;

/**
 * Визуальный steam muffler (бронза / сталь).
 * Пар (CLOUD), пока контроллер active. Без recovery-GUI.
 * Facing: все стороны, включая UP/DOWN.
 */
public class VTBronzeMuffler extends MetaTileEntityMultiblockPart implements
        IMultiblockAbilityPart<IMufflerHatch>, ITieredMetaTileEntity, IMufflerHatch {

    public enum Variant {
        BRONZE,
        STEEL
    }

    private final Variant variant;
    private boolean frontFaceFree;

    public VTBronzeMuffler(ResourceLocation metaTileEntityId, Variant variant) {
        super(metaTileEntityId, variant == Variant.BRONZE ? 0 : 1);
        this.variant = variant;
    }

    /** Обратная совместимость со старым конструктором (tier ignored → BRONZE). */
    public VTBronzeMuffler(ResourceLocation metaTileEntityId, int tier) {
        this(metaTileEntityId, tier <= 0 ? Variant.BRONZE : Variant.STEEL);
    }

    public Variant getVariant() {
        return variant;
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTBronzeMuffler(metaTileEntityId, variant);
    }

    @Override
    public boolean isValidFrontFacing(EnumFacing facing) {
        return true; // UP/DOWN разрешены
    }

    @Override
    public void update() {
        super.update();
        if (getWorld().isRemote) {
            if (getController() instanceof MultiblockWithDisplayBase controller && controller.isActive()) {
                // Пар для steam-структур
                VanillaParticleEffects.mufflerEffect(this, EnumParticleTypes.CLOUD);
            }
        } else if (getOffsetTimer() % 10 == 0) {
            boolean free = checkFrontFaceFree();
            if (free != this.frontFaceFree) {
                this.frontFaceFree = free;
                writeCustomData(VTDataCodes.BRONZE_MUFFLER_OBSTRUCTED,
                        buffer -> buffer.writeBoolean(this.frontFaceFree));
            }
        }
    }

    @Override
    public void recoverItemsTable(List<ItemStack> list) {
        // только визуал
    }

    @Override
    public boolean isFrontFaceFree() {
        return frontFaceFree;
    }

    private boolean checkFrontFaceFree() {
        BlockPos frontPos = getPos().offset(getFrontFacing());
        IBlockState blockState = getWorld().getBlockState(frontPos);

        if (getController() instanceof MultiblockWithDisplayBase controller && controller.isActive()) {
            if (GTUtility.tryBreakSnow(getWorld(), frontPos, blockState, true)) {
                return true;
            }
            return blockState.getBlock().isAir(blockState, getWorld(), frontPos);
        }
        return blockState.getBlock().isAir(blockState, getWorld(), frontPos)
                || GTUtility.isBlockSnow(blockState);
    }

    @Override
    public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeBoolean(this.frontFaceFree);
    }

    @Override
    public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        this.frontFaceFree = buf.readBoolean();
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == VTDataCodes.BRONZE_MUFFLER_OBSTRUCTED) {
            this.frontFaceFree = buf.readBoolean();
        }
    }

    @Override
    public void renderMetaTileEntity(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline) {
        super.renderMetaTileEntity(renderState, translation, pipeline);
        if (shouldRenderOverlay()) {
            Textures.MUFFLER_OVERLAY.renderSided(getFrontFacing(), renderState, translation, pipeline);
        }
    }

    @Override
    public MultiblockAbility<IMufflerHatch> getAbility() {
        return variant == Variant.STEEL
                ? GTVoidTechTraceabilityPredicate.STEEL_MUFFLER_ABILITY
                : GTVoidTechTraceabilityPredicate.BRONZE_MUFFLER_ABILITY;
    }

    @Override
    public void registerAbilities(List<IMufflerHatch> abilityList) {
        abilityList.add(this);
    }

    @Override
    protected boolean openGUIOnRightClick() {
        return false;
    }

    @Override
    protected ModularUI createUI(EntityPlayer entityPlayer) {
        return null;
    }

    @Override
    public ICubeRenderer getBaseTexture() {
        return variant == Variant.STEEL
                ? Textures.SOLID_STEEL_CASING
                : Textures.BRONZE_PLATED_BRICKS;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World player, List<String> tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        if (variant == Variant.STEEL) {
            tooltip.add(I18n.format("gtvoidtech.machine.steel_muffler.tooltip.1"));
        } else {
            tooltip.add(I18n.format("gtvoidtech.machine.bronze_muffler.tooltip.1"));
        }
        tooltip.add(I18n.format("gtvoidtech.machine.steam_muffler.tooltip.visual"));
        tooltip.add(TooltipHelper.BLINKING_RED + I18n.format("gregtech.machine.muffler_hatch.tooltip2"));
    }

    @Override
    public void addToolUsages(ItemStack stack, @Nullable World world, List<String> tooltip, boolean advanced) {
        tooltip.add(I18n.format("gregtech.tool_action.wrench.set_facing"));
        super.addToolUsages(stack, world, tooltip, advanced);
    }
}
