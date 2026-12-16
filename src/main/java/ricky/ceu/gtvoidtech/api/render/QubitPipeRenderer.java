package ricky.ceu.gtvoidtech.api.render;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.Nullable;

import gregtech.api.pipenet.block.BlockPipe;
import gregtech.api.pipenet.block.IPipeType;
import gregtech.api.pipenet.tile.IPipeTile;
import gregtech.api.unification.material.Material;
import gregtech.client.renderer.pipe.PipeRenderer;
import gregtech.client.renderer.texture.Textures;

import codechicken.lib.vec.uv.IconTransformation;
import ricky.ceu.gtvoidtech.common.pipelike.qubit.QubitPipeType;

@SideOnly(Side.CLIENT)
public class QubitPipeRenderer extends PipeRenderer {

    public static final QubitPipeRenderer INSTANCE = new QubitPipeRenderer();

    private TextureAtlasSprite basicSide, basicIn;
    private TextureAtlasSprite advancedSide, advancedIn;
    private TextureAtlasSprite quantumSide, quantumIn;

    public QubitPipeRenderer() {
        super("gtvoidtech_qubit_cable", new ResourceLocation("gtvoidtech", "qubit_cable"));
    }

    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        registerIcons(event.getMap());
    }

    @Override
    public void registerIcons(TextureMap map) {
        this.basicSide = map.registerSprite(new ResourceLocation("gtvoidtech", "blocks/pipe/qubit_pipe_basic_side"));
        this.basicIn = map.registerSprite(new ResourceLocation("gtvoidtech", "blocks/pipe/qubit_pipe_basic_in"));

        this.advancedSide = map
                .registerSprite(new ResourceLocation("gtvoidtech", "blocks/pipe/qubit_pipe_advanced_side"));
        this.advancedIn = map.registerSprite(new ResourceLocation("gtvoidtech", "blocks/pipe/qubit_pipe_advanced_in"));

        this.quantumSide = map
                .registerSprite(new ResourceLocation("gtvoidtech", "blocks/pipe/qubit_pipe_quantum_side"));
        this.quantumIn = map.registerSprite(new ResourceLocation("gtvoidtech", "blocks/pipe/qubit_pipe_quantum_in"));
    }

    @Override
    public void buildRenderer(PipeRenderContext renderContext, BlockPipe<?, ?, ?> blockPipe,
                              @Nullable IPipeTile<?, ?> pipeTile, IPipeType<?> pipeType,
                              @Nullable Material material) {
        TextureAtlasSprite side = basicSide;
        TextureAtlasSprite in = basicIn;

        if (pipeType == QubitPipeType.ADVANCED) {
            side = advancedSide;
            in = advancedIn;
        } else if (pipeType == QubitPipeType.QUANTUM) {
            side = quantumSide;
            in = quantumIn;
        }

        renderContext.addOpenFaceRender(false, new IconTransformation(in))
                .addSideRender(false, new IconTransformation(side));
    }

    @Override
    public TextureAtlasSprite getParticleTexture(IPipeType<?> pipeType, @Nullable Material material) {
        if (pipeType == QubitPipeType.ADVANCED && advancedSide != null) return advancedSide;
        if (pipeType == QubitPipeType.QUANTUM && quantumSide != null) return quantumSide;
        return basicSide != null ? basicSide : Textures.OPTICAL_PIPE_SIDE;
    }
}
