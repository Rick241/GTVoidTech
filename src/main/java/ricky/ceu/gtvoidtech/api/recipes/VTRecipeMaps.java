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

        HOT_ISOSTATIC_FURNACE = new RecipeMap<>(
                "hot_isostatic_furnace",
                1, 2, 1, 2,
                new HIF_RecipeBuilder(),
                false)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressWidget.MoveType.HORIZONTAL)
                .setSound(GTSoundEvents.ARC);
    }
}
