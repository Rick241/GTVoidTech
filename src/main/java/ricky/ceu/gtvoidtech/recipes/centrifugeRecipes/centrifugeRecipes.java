package ricky.ceu.gtvoidtech.recipes.centrifugeRecipes;

import gregtech.api.GTValues;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.ore.OrePrefix;
import ricky.ceu.gtvoidtech.common.item.VTMetaItem;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;

import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

public class centrifugeRecipes {

    public static void init() {
        RecipeMaps.CENTRIFUGE_RECIPES.recipeBuilder()
                .fluidInputs(void_saturated_gel.getFluid(1000))
                .output(OrePrefix.dust, Unknown, 1)
                .fluidOutputs(void_capture_gel.getFluid(800)) // 80% геля возвращается в цикл
                .duration(400)
                .EUt(GTValues.VA[GTValues.UV])
                .buildAndRegister();
        //Bedrock dust
        RecipeMaps.CENTRIFUGE_RECIPES.recipeBuilder()
                .input(VTMetaItems.MACERATED_BEDROCK_DEBRIS)
                .output(OrePrefix.dustSmall, bedrock_light_fraction, 2)
                .output(OrePrefix.dustSmall, bedrock_heavy_fraction, 1)
                .output(OrePrefix.dustSmall, Vd,1)
                .duration(4000)
                .EUt(GTValues.VA[GTValues.ZPM])
                .buildAndRegister();
    }
}
