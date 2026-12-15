package ricky.ceu.gtvoidtech.api.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.opengl.GL11;

import codechicken.lib.lighting.LightModel;
import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.ColourMultiplier;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.texture.TextureUtils;
import codechicken.lib.vec.Cuboid6;
import codechicken.lib.vec.Matrix4;

import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.client.utils.BloomEffectUtil;
import gregtech.common.ConfigHolder;

public class VTOrientedOverlayRenderer implements ICubeRenderer {

    private final String modid;
    private final String basePath;

    @SideOnly(Side.CLIENT)
    private TextureAtlasSprite spriteNormal;
    @SideOnly(Side.CLIENT)
    private TextureAtlasSprite spriteActive;
    @SideOnly(Side.CLIENT)
    private TextureAtlasSprite spritePaused;

    @SideOnly(Side.CLIENT)
    private TextureAtlasSprite spriteNormalEmissive;
    @SideOnly(Side.CLIENT)
    private TextureAtlasSprite spriteActiveEmissive;
    @SideOnly(Side.CLIENT)
    private TextureAtlasSprite spritePausedEmissive;

    public VTOrientedOverlayRenderer(String modid, String basePath) {
        this.modid = modid;
        this.basePath = basePath;
        Textures.iconRegisters.add(this);
    }

    @SideOnly(Side.CLIENT)
    private boolean textureExists(String path) {
        try {
            Minecraft.getMinecraft().getResourceManager()
                    .getResource(new ResourceLocation(modid, "textures/" + path + ".png"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(TextureMap textureMap) {
        String normalPath = "blocks/" + basePath + "/overlay_front";
        String activePath = "blocks/" + basePath + "/overlay_front_active";
        String pausedPath = "blocks/" + basePath + "/overlay_front_paused";

        this.spriteNormal = textureMap.registerSprite(new ResourceLocation(modid, normalPath));
        this.spriteActive = textureExists(activePath)
                ? textureMap.registerSprite(new ResourceLocation(modid, activePath))
                : this.spriteNormal;
        this.spritePaused = textureExists(pausedPath)
                ? textureMap.registerSprite(new ResourceLocation(modid, pausedPath))
                : this.spriteNormal;

        String normalEmissivePath = "blocks/" + basePath + "/overlay_front_emissive";
        String activeEmissivePath = "blocks/" + basePath + "/overlay_front_active_emissive";
        String pausedEmissivePath = "blocks/" + basePath + "/overlay_front_paused_emissive";

        this.spriteNormalEmissive = textureExists(normalEmissivePath)
                ? textureMap.registerSprite(new ResourceLocation(modid, normalEmissivePath))
                : null;
        this.spriteActiveEmissive = textureExists(activeEmissivePath)
                ? textureMap.registerSprite(new ResourceLocation(modid, activeEmissivePath))
                : this.spriteNormalEmissive;
        this.spritePausedEmissive = textureExists(pausedEmissivePath)
                ? textureMap.registerSprite(new ResourceLocation(modid, pausedEmissivePath))
                : this.spriteNormalEmissive;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderOrientedState(CCRenderState renderState, Matrix4 translation, IVertexOperation[] pipeline,
                                    Cuboid6 bounds, EnumFacing frontFacing, boolean isActive,
                                    boolean isWorkingEnabled) {
        TextureAtlasSprite sprite = isActive ? (isWorkingEnabled ? spriteActive : spritePaused) : spriteNormal;
        if (sprite != null) {
            Textures.renderFace(renderState, translation, pipeline, frontFacing, bounds, sprite,
                    BlockRenderLayer.CUTOUT_MIPPED);
        }

        TextureAtlasSprite emissive = isActive
                ? (isWorkingEnabled ? spriteActiveEmissive : spritePausedEmissive)
                : spriteNormalEmissive;

        if (emissive != null && ConfigHolder.client.machinesEmissiveTextures) {
            IVertexOperation[] fullBrightPipeline = ArrayUtils.addAll(
                    pipeline,
                    LightModel.standardLightModel,
                    new ColourMultiplier(0xFFFFFFFF)
            );
            Textures.renderFace(renderState, translation, fullBrightPipeline, frontFacing, bounds, emissive,
                    BloomEffectUtil.getEffectiveBloomLayer());
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public TextureAtlasSprite getParticleSprite() {
        return spriteNormal != null ? spriteNormal : TextureUtils.getMissingSprite();
    }
}
