package ricky.ceu.gtvoidtech.api.recipes;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.widgets.ProgressWidget;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.builders.SimpleRecipeBuilder;
import gregtech.core.sound.GTSoundEvents;

import ricky.ceu.gtvoidtech.api.recipes.builders.HIF_RecipeBuilder;

public final class VTRecipeMaps {

    public static RecipeMap<SimpleRecipeBuilder> BEDROCK_CRUSHER_RECIPES;
    public static RecipeMap<SimpleRecipeBuilder> AIR_COLLECTOR_RECIPES;
    public static RecipeMap<HIF_RecipeBuilder> HOT_ISOSTATIC_FURNACE;
    public static RecipeMap<SimpleRecipeBuilder> DISASSEMBLER_RECIPES;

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
    }
}
