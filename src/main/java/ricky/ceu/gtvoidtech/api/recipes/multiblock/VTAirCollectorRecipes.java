package ricky.ceu.gtvoidtech.api.recipes.multiblock;

import gregtech.api.unification.material.Materials;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.unification.material.materials.VTMatBaseElementMaterials;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;

public class VTAirCollectorRecipes {

    public static void init() {
        VTRecipeMaps.AIR_COLLECTOR_RECIPES.recipeBuilder()
                .fluidInputs(Materials.Air.getFluid(8000))
                .fluidOutputs(VTMaterials.HiPressureAir.getFluid(1000))
                .duration(200)
                .EUt(512)
                .buildAndRegister();

        VTRecipeMaps.AIR_COLLECTOR_RECIPES.recipeBuilder()
                .fluidInputs(Materials.Argon.getFluid(8000))
                .fluidOutputs(VTMaterials.HiPressureArgon.getFluid(1000))
                .duration(200)
                .EUt(2048)
                .buildAndRegister();
    }
}
