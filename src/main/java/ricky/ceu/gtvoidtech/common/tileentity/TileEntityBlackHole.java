package ricky.ceu.gtvoidtech.common.tileentity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.lwjgl.opengl.GL11;

import gregtech.client.renderer.IRenderSetup;
import gregtech.client.shader.postprocessing.BloomType;
import gregtech.client.utils.BloomEffectUtil;
import gregtech.client.utils.EffectRenderContext;
import gregtech.client.utils.IBloomEffect;

public class TileEntityBlackHole extends TileEntity implements IBloomEffect, ITickable {

    @SideOnly(Side.CLIENT)
    private ricky.ceu.gtvoidtech.client.sound.BlackHoleSound activeSound = null;
    @SideOnly(Side.CLIENT)
    private int soundCheckCooldown = 0;
    private boolean holeFormed = false;

    private static final ResourceLocation DISK_TEXTURE = new ResourceLocation("gtvoidtech",
            "textures/blocks/black_hole_disk.png");
    private static final ResourceLocation BEAM_TEXTURE = new ResourceLocation("gtvoidtech",
            "textures/blocks/plasma_beam.png");

    private float targetScale = 1.0F;
    private float currentScale = 1.0F;
    private float prevScale = 1.0F;
    private boolean beamsActive = false;
    private EnumFacing controllerFacing = EnumFacing.NORTH;
    private float massPercent = 0.0F;

    public float getMassPercent() {
        return massPercent;
    }

    private boolean shieldActive = false;

    public boolean isShieldActive() {
        return shieldActive;
    }

    public boolean isHoleFormed() {
        return holeFormed;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (world != null && world.isRemote) {
            BloomEffectUtil.registerBloomRender(
                    RENDER_SETUP,
                    BloomType.UNREAL,
                    this,
                    context -> !this.isInvalid(),
                    this::getWorld);
        }
    }

    @Override
    public void update() {
        if (world != null && world.isRemote) {
            prevScale = currentScale;
            currentScale += (targetScale - currentScale) * 0.1F;
            if (this.holeFormed == true) {
                if (!this.isInvalid()) {
                    if (soundCheckCooldown > 0) {
                        soundCheckCooldown--;
                    } else {
                        soundCheckCooldown = 20;
                        net.minecraft.client.audio.SoundHandler handler = net.minecraft.client.Minecraft.getMinecraft()
                                .getSoundHandler();
                        if (activeSound == null || activeSound.isDonePlaying() ||
                                !handler.isSoundPlaying(activeSound)) {
                            activeSound = new ricky.ceu.gtvoidtech.client.sound.BlackHoleSound(this);
                            handler.playSound(activeSound);
                        }
                    }
                }
            } else if (activeSound != null) {
                net.minecraft.client.Minecraft.getMinecraft().getSoundHandler().stopSound(activeSound);
                activeSound = null;
            }
        }
    }

    public void updateReactorState(float scale, float massPercent, boolean active, boolean shield, boolean holeFormed,
                                   EnumFacing frontFacing) {
        boolean changed = Math.abs(this.targetScale - scale) > 0.01F ||
                Math.abs(this.massPercent - massPercent) > 0.5F || this.beamsActive != active ||
                this.shieldActive != shield || this.holeFormed != holeFormed || this.controllerFacing != frontFacing;

        if (changed) {
            this.targetScale = scale;
            this.massPercent = massPercent;
            this.beamsActive = active;
            this.shieldActive = shield;
            this.holeFormed = holeFormed;
            this.controllerFacing = frontFacing;
            markDirty();
            if (world != null && !world.isRemote) {
                IBlockState state = world.getBlockState(pos);
                world.notifyBlockUpdate(pos, state, state, 3);
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public float getInterpolatedScale(float partialTicks) {
        return prevScale + (currentScale - prevScale) * partialTicks;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setFloat("TargetScale", targetScale);
        compound.setBoolean("BeamsActive", beamsActive);
        compound.setByte("Facing", (byte) controllerFacing.getHorizontalIndex());
        compound.setBoolean("ShieldActive", shieldActive);
        compound.setBoolean("HoleFormed", holeFormed);
        compound.setFloat("MassPercent", massPercent);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        this.targetScale = compound.hasKey("TargetScale") ? compound.getFloat("TargetScale") : 1.0F;
        this.beamsActive = compound.getBoolean("BeamsActive");
        this.controllerFacing = EnumFacing.byHorizontalIndex(compound.getByte("Facing"));
        this.shieldActive = compound.getBoolean("ShieldActive");
        this.holeFormed = compound.getBoolean("HoleFormed");
        this.massPercent = compound.getFloat("MassPercent");

        if (world != null && world.isRemote && currentScale == 1.0F) {
            this.currentScale = this.targetScale;
            this.prevScale = this.targetScale;
        }
    }

    @Nullable
    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 1, getUpdateTag());
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        readFromNBT(pkt.getNbtCompound());
    }

    @SideOnly(Side.CLIENT)
    private static final IRenderSetup RENDER_SETUP = new IRenderSetup() {

        @Override
        public void preDraw(BufferBuilder buffer) {
            GlStateManager.enableTexture2D();
            GlStateManager.enableBlend();
            // Аддитивное смешивание (ONE, ONE) делает лучи максимально яркими в Bloom-шейдере GTCEu!
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            GlStateManager.disableLighting();
            GlStateManager.disableAlpha();
            GlStateManager.disableCull();
            GlStateManager.depthMask(false);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        }

        @Override
        public void postDraw(BufferBuilder buffer) {
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.depthMask(true);
            GlStateManager.enableCull();
            GlStateManager.enableAlpha();
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
        }
    };

    @Override
    @SideOnly(Side.CLIENT)
    public void renderBloomEffect(@Nonnull BufferBuilder buffer, @Nonnull EffectRenderContext context) {
        if (this.isInvalid() || world == null) return;

        double x = pos.getX() + 0.5 - context.cameraX();
        double y = pos.getY() + 0.5 - context.cameraY();
        double z = pos.getZ() + 0.5 - context.cameraZ();

        Minecraft mc = Minecraft.getMinecraft();
        float time = world.getTotalWorldTime() + context.partialTicks();

        if (beamsActive) {
            renderInjectionBeams(mc, buffer, x, y, z, time);
        }
    }

    @SideOnly(Side.CLIENT)
    private void renderInjectionBeams(Minecraft mc, BufferBuilder buffer, double x, double y, double z, float time) {
        mc.getTextureManager().bindTexture(BEAM_TEXTURE);

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);

        float yawAngle = 0.0F;
        switch (controllerFacing) {
            case SOUTH:
                yawAngle = 0.0F;
                break;
            case NORTH:
                yawAngle = 180.0F;
                break;
            case EAST:
                yawAngle = 90.0F;
                break;
            case WEST:
                yawAngle = -90.0F;
                break;
        }
        GlStateManager.rotate(yawAngle, 0.0F, 1.0F, 0.0F);

        float outerWidth = 0.20F + 0.03F * (float) Math.sin(time * 0.40F);
        float coreWidth = 0.075F + 0.015F * (float) Math.sin(time * 0.40F);
        float uOffset = (time * 0.12F) % 1.0F;

        // 4 симметричных источника лучей для уравновешивания аккреции:
        // левый люк, правый люк, задний люк и внутренний эмиттер контроллера спереди (+Z)
        double[][] beamOrigins = {
                { -14.2, 0.0, 0.0 }, // Левый люк
                { 14.2, 0.0, 0.0 }, // Правый люк
                { 0.0, 0.0, -14.2 }, // Задний люк
                { 0.0, 0.0, 14.2 }  // Передний эмиттер (контроллер)
        };

        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);

        for (int b = 0; b < beamOrigins.length; b++) {
            double bx = beamOrigins[b][0];
            double by = beamOrigins[b][1];
            double bz = beamOrigins[b][2];
            double len = Math.hypot(bx, bz);

            // Передний луч (b == 3) делаем чуть компактнее и мягче по яркости, чтобы он не слепил камеру у контроллера
            boolean isFrontBeam = (b == 3);
            float wScale = isFrontBeam ? 0.72F : 1.0F;
            float brightScale = isFrontBeam ? 0.55F : 1.0F;

            double curOuter = outerWidth * wScale;
            double curCore = coreWidth * wScale;

            // 1. Внешний золотисто-оранжевый ореол луча (мягкий Bloom)
            double pxOut = (-bz / len) * curOuter;
            double pzOut = (bx / len) * curOuter;

            float rOut = 0.80F * brightScale;
            float gOut = 0.38F * brightScale;
            float bOut = 0.06F * brightScale;

            buffer.pos(bx - pxOut, by, bz - pzOut).tex(0.0F - uOffset, 0.0F).color(rOut, gOut, bOut, 0.60F).endVertex();
            buffer.pos(-pxOut * 0.25, 0.0, -pzOut * 0.25).tex(4.0F - uOffset, 0.0F)
                    .color(rOut * 1.15F, gOut * 1.35F, bOut * 1.5F, 0.75F).endVertex();
            buffer.pos(pxOut * 0.25, 0.0, pzOut * 0.25).tex(4.0F - uOffset, 1.0F)
                    .color(rOut * 1.15F, gOut * 1.35F, bOut * 1.5F, 0.75F).endVertex();
            buffer.pos(bx + pxOut, by, bz + pzOut).tex(0.0F - uOffset, 1.0F).color(rOut, gOut, bOut, 0.60F).endVertex();

            buffer.pos(bx, by - curOuter, bz).tex(0.0F - uOffset, 0.0F).color(rOut, gOut, bOut, 0.60F).endVertex();
            buffer.pos(0.0, -curOuter * 0.25, 0.0).tex(4.0F - uOffset, 0.0F)
                    .color(rOut * 1.15F, gOut * 1.35F, bOut * 1.5F, 0.75F).endVertex();
            buffer.pos(0.0, curOuter * 0.25, 0.0).tex(4.0F - uOffset, 1.0F)
                    .color(rOut * 1.15F, gOut * 1.35F, bOut * 1.5F, 0.75F).endVertex();
            buffer.pos(bx, by + curOuter, bz).tex(0.0F - uOffset, 1.0F).color(rOut, gOut, bOut, 0.60F).endVertex();

            // 2. Внутренний раскалённый стержень луча
            double pxCore = (-bz / len) * curCore;
            double pzCore = (bx / len) * curCore;

            float rCore = 1.00F * brightScale;
            float gCore = 0.85F * brightScale;
            float bCore = 0.55F * brightScale;

            buffer.pos(bx - pxCore, by, bz - pzCore).tex(0.0F - uOffset, 0.0F).color(rCore, gCore, bCore, 0.85F)
                    .endVertex();
            buffer.pos(-pxCore * 0.2, 0.0, -pzCore * 0.2).tex(4.0F - uOffset, 0.0F)
                    .color(1.0F * brightScale, 0.95F * brightScale, 0.85F * brightScale, 0.95F).endVertex();
            buffer.pos(pxCore * 0.2, 0.0, pzCore * 0.2).tex(4.0F - uOffset, 1.0F)
                    .color(1.0F * brightScale, 0.95F * brightScale, 0.85F * brightScale, 0.95F).endVertex();
            buffer.pos(bx + pxCore, by, bz + pzCore).tex(0.0F - uOffset, 1.0F).color(rCore, gCore, bCore, 0.85F)
                    .endVertex();

            buffer.pos(bx, by - curCore, bz).tex(0.0F - uOffset, 0.0F).color(rCore, gCore, bCore, 0.85F).endVertex();
            buffer.pos(0.0, -curCore * 0.2, 0.0).tex(4.0F - uOffset, 0.0F)
                    .color(1.0F * brightScale, 0.95F * brightScale, 0.85F * brightScale, 0.95F).endVertex();
            buffer.pos(0.0, curCore * 0.2, 0.0).tex(4.0F - uOffset, 1.0F)
                    .color(1.0F * brightScale, 0.95F * brightScale, 0.85F * brightScale, 0.95F).endVertex();
            buffer.pos(bx, by + curCore, bz).tex(0.0F - uOffset, 1.0F).color(rCore, gCore, bCore, 0.85F).endVertex();
        }

        Tessellator.getInstance().draw();
        GlStateManager.popMatrix();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldRenderBloomEffect(@Nonnull EffectRenderContext context) {
        return !this.isInvalid() && context.camera().isBoundingBoxInFrustum(getRenderBoundingBox());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos).grow(16.0);
    }
}
