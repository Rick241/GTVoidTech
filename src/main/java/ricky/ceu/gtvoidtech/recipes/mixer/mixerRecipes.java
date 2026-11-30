package ricky.ceu.gtvoidtech.recipes.mixer;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import gregtech.api.recipes.RecipeMaps;
import ricky.ceu.gtvoidtech.api.unification.material.materials.VTMatBaseElementMaterials;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;


public class mixerRecipes {

    private mixerRecipes() {};

    public static void init() {
        RecipeMaps.MIXER_RECIPES.recipeBuilder()
                .circuitMeta(1)
                .input(dust, Carbon, 1)
                .input(dust, Copper, 1)
                .input(dust, Molybdenum, 1)
                .input(dust, NiobiumTitanium, 1)
                .input(dust, Vanadium, 1)
                .input(dust, Chrome, 1)
                .output(dust, SiliconCarbide, 9)
                .EUt(VA[EV])
                .duration(120)
                .buildAndRegister();
    }
}
