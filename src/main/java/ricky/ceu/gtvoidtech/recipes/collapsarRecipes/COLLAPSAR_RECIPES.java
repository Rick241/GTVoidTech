package ricky.ceu.gtvoidtech.recipes.collapsarRecipes;

import gregtech.api.GTValues;
import gregtech.api.unification.material.Materials;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;

public class COLLAPSAR_RECIPES {

    public static void init() {
        VTRecipeMaps.COLLAPSAR_RECIPES.recipeBuilder()
                .fluidInputs(Materials.Americium.getPlasma(1000), Materials.Neutronium.getFluid(288))
                .fluidOutputs(Materials.Tritanium.getFluid(500))
                .singularityMass(150.0)
                .EUt(GTValues.VA[GTValues.UIV])
                .duration(200)
                .buildAndRegister();
    }
}
