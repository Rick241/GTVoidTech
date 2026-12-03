package ricky.ceu.gtvoidtech.recipes.autoclaveRecipes;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import gregtech.api.recipes.RecipeMaps;

public class autoclaveRecipes {

    public static void init() {
        RecipeMaps.AUTOCLAVE_RECIPES.recipeBuilder()
                .duration(240).EUt(VA[EV])
                .input(dust, Gallium, 1)
                .fluidInputs(Nitrogen.getFluid(1000))
                .output(gem, GalliumNitride, 1) // Сразу получаем кристалл GaN!
                .buildAndRegister();
    }
}
