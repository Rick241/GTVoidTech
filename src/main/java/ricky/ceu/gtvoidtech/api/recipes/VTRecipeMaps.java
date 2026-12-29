package ricky.ceu.gtvoidtech.api.recipes;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.widgets.ProgressWidget;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.builders.ComputationRecipeBuilder;
import gregtech.api.recipes.builders.SimpleRecipeBuilder;
import gregtech.core.sound.GTSoundEvents;

import ricky.ceu.gtvoidtech.api.recipes.builders.HIF_RecipeBuilder;
import ricky.ceu.gtvoidtech.api.recipes.builders.QubitGenRecipeBuilder;
import ricky.ceu.gtvoidtech.api.recipes.builders.QubitRecipeBuilder;

public class VTRecipeMaps {

    // Все поля final — инициализация происходит при загрузке класса
    public static final RecipeMap<SimpleRecipeBuilder> BEDROCK_CRUSHER_RECIPES = new RecipeMap<>(
            "bedrock_crusher",
            1, 1, 1, 0,
            new SimpleRecipeBuilder(),
            false)
                    .setSound(GTSoundEvents.MOTOR);

    public static final RecipeMap<SimpleRecipeBuilder> AIR_COLLECTOR_RECIPES = new RecipeMap<>(
            "air_collector",
            1, 0, 1, 1,
            new SimpleRecipeBuilder(),
            false);

    public static final RecipeMap<HIF_RecipeBuilder> HOT_ISOSTATIC_FURNACE = new RecipeMap<>(
            "hot_isostatic_furnace",
            4, 2, 1, 2,
            new HIF_RecipeBuilder(),
            false)
                    .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressWidget.MoveType.HORIZONTAL)
                    .setSound(GTSoundEvents.FURNACE);

    public static final RecipeMap<SimpleRecipeBuilder> DISASSEMBLER_RECIPES = new RecipeMap<>(
            "vt_disassembler",
            1, 9, 0, 0,
            new SimpleRecipeBuilder(),
            false)
                    .setSound(GTSoundEvents.ASSEMBLER)
                    .setProgressBar(GuiTextures.PROGRESS_BAR_UNPACKER, ProgressWidget.MoveType.HORIZONTAL)
                    .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY);

    public static final RecipeMap<ComputationRecipeBuilder> MASS_SPECTROMETER_RECIPES = new RecipeMap<>(
            "mass_spectrometer",
            2, 2, 1, 0,
            new ComputationRecipeBuilder(), false)
                    .setSlotOverlay(false, false, false, GuiTextures.DUST_OVERLAY)
                    .setSlotOverlay(false, false, true, GuiTextures.DATA_ORB_OVERLAY)
                    .setSlotOverlay(true, false, false, GuiTextures.DUST_OVERLAY)
                    .setSlotOverlay(true, false, true, GuiTextures.DATA_ORB_OVERLAY)
                    .setSlotOverlay(false, true, GuiTextures.MOLECULAR_OVERLAY_3)
                    .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, ProgressWidget.MoveType.HORIZONTAL)
                    .setSound(GTSoundEvents.COMPUTATION);

    public static final RecipeMap<SimpleRecipeBuilder> CHEMICAL_PLANT_RECIPES = new RecipeMap<>(
            "chemical_plant",
            9, 9, 6, 6,
            new SimpleRecipeBuilder(), false)
                    .setSlotOverlay(false, false, false, GuiTextures.MOLECULAR_OVERLAY_1)
                    .setSlotOverlay(false, false, true, GuiTextures.MOLECULAR_OVERLAY_2)
                    .setSlotOverlay(false, true, false, GuiTextures.MOLECULAR_OVERLAY_3)
                    .setSlotOverlay(false, true, true, GuiTextures.MOLECULAR_OVERLAY_4)
                    .setSlotOverlay(true, false, GuiTextures.VIAL_OVERLAY_1)
                    .setSlotOverlay(true, true, GuiTextures.VIAL_OVERLAY_2)
                    .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, ProgressWidget.MoveType.HORIZONTAL)
                    .setSound(GTSoundEvents.CHEMICAL_REACTOR);

    public static final RecipeMap<SimpleRecipeBuilder> NEUTRON_COLLECTOR_RECIPES = new RecipeMap<>(
            "neutron_collector",
            1, 2, 1, 1,
            new SimpleRecipeBuilder(),
            false)
                    .setSlotOverlay(false, false, GuiTextures.INT_CIRCUIT_OVERLAY)
                    .setSlotOverlay(true, false, GuiTextures.DUST_OVERLAY)
                    .setSlotOverlay(false, true, GuiTextures.VIAL_OVERLAY_1)
                    .setSlotOverlay(true, true, GuiTextures.VIAL_OVERLAY_2)
                    .setProgressBar(GuiTextures.PROGRESS_BAR_FUSION, ProgressWidget.MoveType.HORIZONTAL)
                    .setSound(GTSoundEvents.COMPUTATION);

    public static final RecipeMap<SimpleRecipeBuilder> BIO_REACTOR_RECIPES = new RecipeMap<>(
            "bio_reactor",
            3, 3, 5, 2,
            new SimpleRecipeBuilder(),
            false)
                    .setSlotOverlay(false, false, GuiTextures.MOLECULAR_OVERLAY_1)
                    .setSlotOverlay(false, true, GuiTextures.MOLECULAR_OVERLAY_3)
                    .setSlotOverlay(true, false, GuiTextures.MOLECULAR_OVERLAY_2)
                    .setSlotOverlay(true, true, GuiTextures.MOLECULAR_OVERLAY_4)
                    .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW_MULTIPLE, ProgressWidget.MoveType.HORIZONTAL)
                    .setSound(GTSoundEvents.CHEMICAL_REACTOR);

    public static final RecipeMap<QubitGenRecipeBuilder> QUANTUM_COMPUTER_RECIPES = new RecipeMap<>(
            "quantum_computer",
            1, 0, 0, 0,
            new QubitGenRecipeBuilder(),
            false)
                    .allowEmptyOutput()
                    .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY)
                    .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressWidget.MoveType.HORIZONTAL)
                    .setSound(GTSoundEvents.COMPUTATION);

    public static final RecipeMap<QubitRecipeBuilder> CIRCUIT_ASSEMBLY_LINE_RECIPES = new RecipeMap<>(
            "circuit_assembly_line",
            6, 1, 1, 0,
            new QubitRecipeBuilder(),
            false)
                    .setSlotOverlay(false, false, GuiTextures.CIRCUIT_OVERLAY)
                    .setSlotOverlay(true, false, GuiTextures.CIRCUIT_OVERLAY)
                    .setProgressBar(GuiTextures.PROGRESS_BAR_CIRCUIT_ASSEMBLER, ProgressWidget.MoveType.HORIZONTAL)
                    .setSound(GTSoundEvents.ASSEMBLER);

    private VTRecipeMaps() {}

    // Метод init() оставлен пустым для обратной совместимости, если где-то вызывается
    public static void init() {
        // Инициализация теперь происходит при загрузке класса
    }
}
