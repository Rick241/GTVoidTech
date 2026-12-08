package ricky.ceu.gtvoidtech.recipes.centrifugeRecipes;

import gregtech.api.GTValues;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.ore.OrePrefix;

import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;

public class centrifugeRecipes {

    public static void init() {
        RecipeMaps.CENTRIFUGE_RECIPES.recipeBuilder()
                .fluidInputs(VTMaterials.void_saturated_gel.getFluid(1000))
                .output(OrePrefix.dust, VTMaterials.Unknown, 1)
                .fluidOutputs(VTMaterials.void_capture_gel.getFluid(800)) // 80% геля возвращается в цикл
                .duration(400)
                .EUt(GTValues.VA[GTValues.UV])
                .buildAndRegister();
    }
}
