package ricky.ceu.gtvoidtech.api.render;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import gregtech.api.gui.resources.TextureArea;
import gregtech.client.renderer.texture.cube.OrientedOverlayRenderer;

@SideOnly(Side.CLIENT)
public final class VTTextures {

    // Базовая текстура корпуса — используется как ICubeRenderer
    public static VTSimpleOverlayRenderer BEDROCK_CRUSHER_CASING;
    public static VTSimpleOverlayRenderer PRESSURE_BOOSTER_CASING;
    public static VTSimpleOverlayRenderer HOT_ISOSTATIC_FURNACE_CASING;
    public static VTSimpleOverlayRenderer PRESSURE_HATCH_MP;
    public static VTSimpleOverlayRenderer BIO_REACTOR;

    public static VTSimpleOverlayRenderer HYPER_PLASMA_CASING;

    public static VTSimpleOverlayRenderer VDA_CASING;

    public static VTSimpleOverlayRenderer HIF_CASING_1;
    public static VTSimpleOverlayRenderer HIF_CASING_2;
    public static VTSimpleOverlayRenderer HIF_CASING_3;
    public static VTSimpleOverlayRenderer HIF_CASING_4;
    public static VTSimpleOverlayRenderer HIF_CASING_5;
    public static VTSimpleOverlayRenderer VOID_DUST_COLLECTOR_CASING;
    public static VTSimpleOverlayRenderer VOID_FILTER_CASING;
    public static VTSimpleOverlayRenderer SPECTROMETER_CASING;

    // Фронтальный оверлей (показывает состояние машины)
    public static OrientedOverlayRenderer BEDROCK_CRUSHER_OVERLAY;
    public static OrientedOverlayRenderer PRESSURE_BOOSTER_OVERLAY;
    public static OrientedOverlayRenderer HOT_ISOSTATIC_FURNACE_OVERLAY;
    public static VTOrientedOverlayRenderer VOID_DUST_COLLECTOR_OVERLAY;
    public static VTOrientedOverlayRenderer VOID_FILTER_OVERLAY;
    public static VTSimpleOverlayRenderer VOID_SCANNER_OVERLAY;
    public static OrientedOverlayRenderer QUANTUM_PC_OVERLAY;

    public static final TextureArea PRESSURE_MODE = new TextureArea(
            new ResourceLocation("gtvoidtech", "textures/gui/pressure_mode_switch_ico.png"),
            0.0, 0.0, 1.0, 1.0);

    public static void preInit() {
        // Если потребуется дополнительная инициализация, она здесь

        HYPER_PLASMA_CASING = new VTSimpleOverlayRenderer("gtvoidtech", "casings/large_multiblock/hyper_plasma_casing");

        VDA_CASING = new VTSimpleOverlayRenderer("gtvoidtech", "casings/vda_casing");

        BEDROCK_CRUSHER_CASING = new VTSimpleOverlayRenderer("gtvoidtech", "casings/large_multiblock/bedrock_crusher");
        BEDROCK_CRUSHER_OVERLAY = new OrientedOverlayRenderer("multiblock/bedrock_crusher");

        PRESSURE_BOOSTER_CASING = new VTSimpleOverlayRenderer("gtvoidtech", "casings/large_multiblock/maraging_steel");
        PRESSURE_BOOSTER_OVERLAY = new OrientedOverlayRenderer("multiblock/large_macerator");

        HOT_ISOSTATIC_FURNACE_CASING = new VTSimpleOverlayRenderer("gtvoidtech",
                "casings/large_multiblock/alumina_isolating_casing");
        HOT_ISOSTATIC_FURNACE_OVERLAY = new OrientedOverlayRenderer("multiblock/large_macerator");

        PRESSURE_HATCH_MP = new VTSimpleOverlayRenderer("gtvoidtech", "casings/multiblockparts/pressure_hatch");

        HIF_CASING_1 = new VTSimpleOverlayRenderer("gtvoidtech", "casings/hif/hif_casing1");
        HIF_CASING_2 = new VTSimpleOverlayRenderer("gtvoidtech", "casings/hif/hif_casing2");
        HIF_CASING_3 = new VTSimpleOverlayRenderer("gtvoidtech", "casings/hif/hif_casing3");
        HIF_CASING_4 = new VTSimpleOverlayRenderer("gtvoidtech", "casings/hif/hif_casing4");
        HIF_CASING_5 = new VTSimpleOverlayRenderer("gtvoidtech", "casings/hif/hif_casing5");

        BIO_REACTOR = new VTSimpleOverlayRenderer("gtvoidtech", "casings/bio_reactor_casing");

        VOID_DUST_COLLECTOR_CASING = new VTSimpleOverlayRenderer("gtvoidtech", "casings/tritanium_casing");
        VOID_DUST_COLLECTOR_OVERLAY = new VTOrientedOverlayRenderer("gtvoidtech", "multiblock");

        VOID_FILTER_CASING = new VTSimpleOverlayRenderer("gtvoidtech", "casings/tritanium_casing");
        VOID_FILTER_OVERLAY = new VTOrientedOverlayRenderer("gtvoidtech", "cooler");

        VOID_SCANNER_OVERLAY = new VTSimpleOverlayRenderer("gtvoidtech", "overlays/filter_overlay2");

        SPECTROMETER_CASING = new VTSimpleOverlayRenderer("gtvoidtech", "casings/spectrometer_casing");

        QUANTUM_PC_OVERLAY = new OrientedOverlayRenderer("gtvoidtech:overlays/quantum_pc");

        QubitPipeRenderer.INSTANCE.preInit();
    }
}
