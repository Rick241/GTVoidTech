package ricky.ceu.gtvoidtech.api.recipes;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.widgets.ProgressWidget;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.builders.ComputationRecipeBuilder;
import gregtech.api.recipes.builders.SimpleRecipeBuilder;
import gregtech.core.sound.GTSoundEvents;

import ricky.ceu.gtvoidtech.api.recipes.builders.CollapsarRecipeBuilder;
import ricky.ceu.gtvoidtech.api.recipes.builders.HIF_RecipeBuilder;
import ricky.ceu.gtvoidtech.api.recipes.builders.QubitGenRecipeBuilder;

public final class VTRecipeMaps {

    public static RecipeMap<SimpleRecipeBuilder> BEDROCK_CRUSHER_RECIPES;
    public static RecipeMap<SimpleRecipeBuilder> AIR_COLLECTOR_RECIPES;
    public static RecipeMap<HIF_RecipeBuilder> HOT_ISOSTATIC_FURNACE;
    public static RecipeMap<SimpleRecipeBuilder> DISASSEMBLER_RECIPES;
    public static RecipeMap<ComputationRecipeBuilder> MASS_SPECTROMETER_RECIPES;
    public static RecipeMap<SimpleRecipeBuilder> CHEMICAL_PLANT_RECIPES;
    public static RecipeMap<SimpleRecipeBuilder> NEUTRON_COLLECTOR_RECIPES;
    public static RecipeMap<CollapsarRecipeBuilder> COLLAPSAR_RECIPES;
    public static RecipeMap<SimpleRecipeBuilder> BIO_REACTOR_RECIPES;
    public static RecipeMap<QubitGenRecipeBuilder> QUANTUM_COMPUTER_RECIPES;
    public static RecipeMap<SimpleRecipeBuilder> CIRCUIT_ASSEMBLY_LINE_RECIPES;

    private VTRecipeMaps() {}

    public static void init() {
        BEDROCK_CRUSHER_RECIPES = new RecipeMap<>(
                "bedrock_crusher",
                1, 1, 1, 0,
                new SimpleRecipeBuilder(),
                false)
                        .setSound(GTSoundEvents.MOTOR);

        AIR_COLLECTOR_RECIPES = new RecipeMap<>(
                "air_collector",
                1, 0, 1, 1,
                new SimpleRecipeBuilder(),
                false);

        // В VTRecipeMaps.java:
        HOT_ISOSTATIC_FURNACE = new RecipeMap<>(
                "hot_isostatic_furnace",
                4, // maxInputs (до 3 ингредиентов + схема)
                2, // maxOutputs
                1, // maxFluidInputs
                2, // maxFluidOutputs
                new HIF_RecipeBuilder(),
                false)
                        .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressWidget.MoveType.HORIZONTAL)
                        .setSound(GTSoundEvents.FURNACE);

        DISASSEMBLER_RECIPES = new RecipeMap<>(
                "vt_disassembler",
                1, // maxInputs (1 входной слот)
                9, // maxOutputs (9 выходных слотов — сетка 3x3)
                0, // maxFluidInputs
                0, // maxFluidOutputs
                new SimpleRecipeBuilder(),
                false)
                        .setSound(GTSoundEvents.ASSEMBLER)
                        .setProgressBar(GuiTextures.PROGRESS_BAR_UNPACKER, ProgressWidget.MoveType.HORIZONTAL)
                        .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY);

        MASS_SPECTROMETER_RECIPES = new RecipeMap<>(
                "mass_spectrometer",
                2, // 1: неопознанный материал (пыль), 2: пустая Сфера данных (Data Orb)
                2, // 1: опознанный материал (пыль Vd), 2: Сфера данных с записью анализа
                1, // 1 входная жидкость: плазма из Plasma Input Hatch
                0,
                new ComputationRecipeBuilder(), false)
                        .setSlotOverlay(false, false, false, GuiTextures.DUST_OVERLAY)
                        .setSlotOverlay(false, false, true, GuiTextures.DATA_ORB_OVERLAY)
                        .setSlotOverlay(true, false, false, GuiTextures.DUST_OVERLAY)
                        .setSlotOverlay(true, false, true, GuiTextures.DATA_ORB_OVERLAY)
                        .setSlotOverlay(false, true, GuiTextures.MOLECULAR_OVERLAY_3)
                        .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, ProgressWidget.MoveType.HORIZONTAL)
                        .setSound(GTSoundEvents.COMPUTATION);

        CHEMICAL_PLANT_RECIPES = new RecipeMap<>(
                "chemical_plant",
                9, // макс. предметных входов
                9, // макс. предметных выходов
                6, // макс. жидкостных входов
                6, // макс. жидкостных выходов
                new SimpleRecipeBuilder(), false)
                        .setSlotOverlay(false, false, false, GuiTextures.MOLECULAR_OVERLAY_1)
                        .setSlotOverlay(false, false, true, GuiTextures.MOLECULAR_OVERLAY_2)
                        .setSlotOverlay(false, true, false, GuiTextures.MOLECULAR_OVERLAY_3)
                        .setSlotOverlay(false, true, true, GuiTextures.MOLECULAR_OVERLAY_4)
                        .setSlotOverlay(true, false, GuiTextures.VIAL_OVERLAY_1)
                        .setSlotOverlay(true, true, GuiTextures.VIAL_OVERLAY_2)
                        .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, ProgressWidget.MoveType.HORIZONTAL)
                        .setSound(GTSoundEvents.CHEMICAL_REACTOR);

        NEUTRON_COLLECTOR_RECIPES = new RecipeMap<>(
                "neutron_collector",
                1, // 1 входной слот (для интегрированной схемы .circuitMeta(1) или линзы/фокусировщика)
                2, // 2 выходных слота (основная пыль + побочные экзотические частицы)
                1, // 1 входная жидкость (например, криогенный хладагент для стабилизации приёмника)
                1, // 1 выходная жидкость (например, жидкий Heavy Lepton или нейтронная плазма)
                new SimpleRecipeBuilder(),
                false)
                        .setSlotOverlay(false, false, GuiTextures.INT_CIRCUIT_OVERLAY)
                        .setSlotOverlay(true, false, GuiTextures.DUST_OVERLAY)
                        .setSlotOverlay(false, true, GuiTextures.VIAL_OVERLAY_1)
                        .setSlotOverlay(true, true, GuiTextures.VIAL_OVERLAY_2)
                        .setProgressBar(GuiTextures.PROGRESS_BAR_FUSION, ProgressWidget.MoveType.HORIZONTAL)
                        .setSound(GTSoundEvents.COMPUTATION);

        COLLAPSAR_RECIPES = new RecipeMap<>(
                "collapsar_reactor",
                2, // maxInputs
                2, // maxOutputs
                4, // maxFluidInputs
                2, // maxFluidOutputs
                new CollapsarRecipeBuilder(),
                false)
                        .setSlotOverlay(false, false, GuiTextures.EXTRACTOR_OVERLAY)
                        .setProgressBar(GuiTextures.PROGRESS_BAR_FUSION, ProgressWidget.MoveType.HORIZONTAL);

        BIO_REACTOR_RECIPES = new RecipeMap<>(
                "bio_reactor",
                3, // макс. входов предметов (бактерии, стволовые клетки, подложки, чашка Петри)
                3, // макс. выходов предметов
                5, // макс. входов жидкостей (питательная среда, PBS, газы)
                2, // макс. выходов жидкостей
                new SimpleRecipeBuilder(),
                false)
                        .setSlotOverlay(false, false, GuiTextures.MOLECULAR_OVERLAY_1)
                        .setSlotOverlay(false, true, GuiTextures.MOLECULAR_OVERLAY_3)
                        .setSlotOverlay(true, false, GuiTextures.MOLECULAR_OVERLAY_2)
                        .setSlotOverlay(true, true, GuiTextures.MOLECULAR_OVERLAY_4)
                        .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, ProgressWidget.MoveType.HORIZONTAL)
                        .setSound(GTSoundEvents.CHEMICAL_REACTOR);

        QUANTUM_COMPUTER_RECIPES = new RecipeMap<>(
                "quantum_computer",
                1, // 1 вход предметов (процессор из Input Bus)
                0, // 0 выходов предметов
                0, // 0 входов жидкостей
                0, // 0 выходов жидкостей
                new QubitGenRecipeBuilder(),
                false)
                        .allowEmptyOutput()
                        .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY)
                        .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressWidget.MoveType.HORIZONTAL)
                        .setSound(GTSoundEvents.COMPUTATION);

        CIRCUIT_ASSEMBLY_LINE_RECIPES = new RecipeMap<>(
                "circuit_assembly_line",
                6, // до 6 входов предметов (ULV Input Bus по сегментам линии)
                1, // 1 выход предметов (готовые микросхемы)
                1, // 1 вход жидкости (припой: Soldering Alloy / Indalloy / и т.д.)
                0, // 0 выходов жидкостей
                new SimpleRecipeBuilder(),
                false
        )
                .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY)
                .setSlotOverlay(true, false, GuiTextures.CIRCUIT_OVERLAY)
                .setProgressBar(GuiTextures.PROGRESS_BAR_CIRCUIT_ASSEMBLER, ProgressWidget.MoveType.HORIZONTAL)
                .setSound(GTSoundEvents.ASSEMBLER);

    }
}
