package ricky.ceu.gtvoidtech.api.render;

import gregtech.api.gui.resources.TextureArea;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import gregtech.client.renderer.texture.cube.OrientedOverlayRenderer;
import gregtech.client.renderer.texture.cube.SimpleOverlayRenderer;

import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public final class VTTextures {

    // Базовая текстура корпуса — используется как ICubeRenderer
    public static SimpleOverlayRenderer BEDROCK_CRUSHER_CASING;
    public static SimpleOverlayRenderer PRESSURE_BOOSTER_CASING;
    public static SimpleOverlayRenderer HOT_ISOSTATIC_FURNACE_CASING;
    public static SimpleOverlayRenderer PRESSURE_HATCH_MP;

    // Фронтальный оверлей (показывает состояние машины)
    public static OrientedOverlayRenderer BEDROCK_CRUSHER_OVERLAY;
    public static OrientedOverlayRenderer PRESSURE_BOOSTER_OVERLAY;
    public static OrientedOverlayRenderer HOT_ISOSTATIC_FURNACE_OVERLAY;


    public static final TextureArea PRESSURE_MODE = new TextureArea(
            new ResourceLocation("gtvoidtech", "textures/gui/pressure_mode_switch_ico.png"),
            0.0, 0.0, 1.0, 1.0
    );

    public static void preInit() {
        // Если потребуется дополнительная инициализация, она здесь

        BEDROCK_CRUSHER_CASING = new SimpleOverlayRenderer("casings/large_multiblock/bedrock_crusher");
        BEDROCK_CRUSHER_OVERLAY = new OrientedOverlayRenderer("multiblock/bedrock_crusher");

        PRESSURE_BOOSTER_CASING = new SimpleOverlayRenderer("casings/large_multiblock/maraging_steel");
        PRESSURE_BOOSTER_OVERLAY = new OrientedOverlayRenderer("multiblock/large_macerator");

        HOT_ISOSTATIC_FURNACE_CASING = new SimpleOverlayRenderer("casings/large_multiblock/alumina_isolating_casing");
        HOT_ISOSTATIC_FURNACE_OVERLAY = new OrientedOverlayRenderer("multiblock/large_macerator");

        PRESSURE_HATCH_MP = new SimpleOverlayRenderer("casings/multiblockparts/pressure_hatch");
    }
}
