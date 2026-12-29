package ricky.ceu.gtvoidtech.common.metatileentities.multi.multiblockpart;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.Nullable;

import gregtech.api.capability.IMufflerHatch;
import gregtech.api.gui.ModularUI;
import gregtech.api.metatileentity.ITieredMetaTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.*;
import gregtech.api.util.GTUtility;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.client.utils.TooltipHelper;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityMultiblockPart;

import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Matrix4;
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
    private boolean isActive;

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
    public void addToMultiBlock(MultiblockControllerBase controllerBase) {
        super.addToMultiBlock(controllerBase);
        if (!getWorld().isRemote) {
            this.frontFaceFree = checkFrontFaceFree();
            writeCustomData(VTDataCodes.BRONZE_MUFFLER_OBSTRUCTED,
                    buffer -> buffer.writeBoolean(this.frontFaceFree));
        }
    }

    @Override
    public void update() {
        super.update();
        if (getWorld().isRemote) {
            if (getController() == null) {
                this.isActive = false;
            } else if (this.isActive || getController().isActive()) {
                if (!getWorld().isRemote && getOffsetTimer() % 20 == 0) {
                    refreshFrontFaceFree();
                }
                if (getWorld().isRemote && getOffsetTimer() % 4 == 0) {
                    spawnSteamParticles();
                }
            }
        }
    }

    public void setActive(boolean active) {
        if (!getWorld().isRemote && this.isActive != active) {
            this.isActive = active;
            writeCustomData(VTDataCodes.BRONZE_MUFFLER_ACTIVE,
                    buffer -> buffer.writeBoolean(this.isActive));
            markDirty();
        }
    }

    @SideOnly(Side.CLIENT)
    private void spawnSteamParticles() {
        EnumFacing facing = getFrontFacing();
        BlockPos pos = getPos();
        for (int i = 0; i < 3; i++) {
            double x = pos.getX() + 0.5 + facing.getXOffset() * 0.6 + (getWorld().rand.nextDouble() - 0.5) * 0.25;
            double y = pos.getY() + 0.5 + facing.getYOffset() * 0.6 + (getWorld().rand.nextDouble() - 0.5) * 0.25;
            double z = pos.getZ() + 0.5 + facing.getZOffset() * 0.6 + (getWorld().rand.nextDouble() - 0.5) * 0.25;

            double speedX = facing.getXOffset() * 0.08 + (getWorld().rand.nextDouble() - 0.5) * 0.03;
            double speedY = facing.getYOffset() * 0.08 + 0.04;
            double speedZ = facing.getZOffset() * 0.08 + (getWorld().rand.nextDouble() - 0.5) * 0.03;

            net.minecraft.client.particle.Particle cloud = new net.minecraft.client.particle.ParticleCloud(
                    getWorld(), x, y, z, speedX, speedY, speedZ) {

                @Override
                public void onUpdate() {
                    this.prevPosX = this.posX;
                    this.prevPosY = this.posY;
                    this.prevPosZ = this.posZ;

                    if (this.particleAge++ >= this.particleMaxAge) {
                        this.setExpired();
                    }

                    this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
                    this.motionY += 0.004D;

                    // Двигаем частицу только с проверкой коллизии блоков (игнорируя игрока и мобов)
                    this.move(this.motionX, this.motionY, this.motionZ);

                    this.motionX *= 0.96D;
                    this.motionY *= 0.96D;
                    this.motionZ *= 0.96D;

                    if (this.onGround) {
                        this.motionX *= 0.7D;
                        this.motionZ *= 0.7D;
                    }
                }
            };

            net.minecraft.client.Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
        }
    }

    @Override
    public void recoverItemsTable(List<ItemStack> list) {}

    @Override
    public boolean isFrontFaceFree() {
        return this.frontFaceFree;
    }

    private void refreshFrontFaceFree() {
        if (getWorld() == null || getWorld().isRemote) return;
        boolean free = checkFrontFaceFree();
        if (free != this.frontFaceFree) {
            this.frontFaceFree = free;
            writeCustomData(VTDataCodes.BRONZE_MUFFLER_OBSTRUCTED, buf -> buf.writeBoolean(free));
        }
    }

    @Override
    public void removeFromMultiBlock(MultiblockControllerBase controllerBase) {
        setActive(false);
        super.removeFromMultiBlock(controllerBase);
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
        return blockState.getBlock().isAir(blockState, getWorld(), frontPos) || GTUtility.isBlockSnow(blockState);
    }

    @Override
    public void writeInitialSyncData(PacketBuffer buf) {
        super.writeInitialSyncData(buf);
        buf.writeBoolean(this.frontFaceFree);
        buf.writeBoolean(this.isActive);
    }

    @Override
    public void receiveInitialSyncData(PacketBuffer buf) {
        super.receiveInitialSyncData(buf);
        this.frontFaceFree = buf.readBoolean();
        this.isActive = buf.readBoolean();
    }

    @Override
    public void receiveCustomData(int dataId, PacketBuffer buf) {
        super.receiveCustomData(dataId, buf);
        if (dataId == VTDataCodes.BRONZE_MUFFLER_OBSTRUCTED) {
            this.frontFaceFree = buf.readBoolean();
        } else if (dataId == VTDataCodes.BRONZE_MUFFLER_ACTIVE) {
            this.isActive = buf.readBoolean();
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
        return MultiblockAbility.MUFFLER_HATCH;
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
        return variant == Variant.STEEL ? Textures.SOLID_STEEL_CASING : Textures.BRONZE_PLATED_BRICKS;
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
