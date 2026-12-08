package ricky.ceu.gtvoidtech.recipes.chainRecipes;

import static gregtech.api.recipes.RecipeMaps.FORGE_HAMMER_RECIPES;
import static gregtech.api.recipes.RecipeMaps.MACERATOR_RECIPES;
import static ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps.MASS_SPECTROMETER_RECIPES;

import gregtech.api.GTValues;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.common.items.MetaItems;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;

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
