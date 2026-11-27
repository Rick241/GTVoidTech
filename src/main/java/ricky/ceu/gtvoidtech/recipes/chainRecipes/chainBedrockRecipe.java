package ricky.ceu.gtvoidtech.recipes.chainRecipes;

import ricky.ceu.gtvoidtech.common.item.VTMetaItems;

import static gregtech.api.recipes.RecipeMaps.FORGE_HAMMER_RECIPES;
import static gregtech.api.recipes.RecipeMaps.MACERATOR_RECIPES;

public class chainBedrockRecipe {

    public static void init() {
        FORGE_HAMMER_RECIPES.recipeBuilder()
                .input(VTMetaItems.BEDROCK_DEBRIS)
                .output(VTMetaItems.BEDROCK_SHARDS)
                .duration(320)
                .EUt(8000)
                .buildAndRegister();

        MACERATOR_RECIPES.recipeBuilder()
                .input(VTMetaItems.BEDROCK_SHARDS)
                .output(VTMetaItems.MACERATED_BEDROCK_DEBRIS)
                .duration(240)
                .EUt(8000)
                .buildAndRegister();
    }
}
