package ricky.ceu.gtvoidtech.recipes.mixer;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import gregtech.api.recipes.RecipeMaps;

public class mixerRecipes {

    private mixerRecipes() {};

    public static void init() {
        RecipeMaps.MIXER_RECIPES.recipeBuilder().duration(120).EUt(VA[EV])
                .input(dust, Carbon, 3)
                .input(dust, Copper, 2)
                .input(dust, Molybdenum, 1)
                .input(dust, NiobiumTitanium, 1)
                .input(dust, Chrome, 1)
                .input(dust, Vanadium, 1)
                .output(dust, HSLA_Steel, 9)
                .buildAndRegister();

        RecipeMaps.CENTRIFUGE_RECIPES.recipeBuilder()
                .duration(160).EUt(VA[MV])
                .input(dust, Ruby, 6)
                .output(dust, Aluminum_oxide, 5)
                .chancedOutput(dust, Chrome, 1, 5000, 500)
                .buildAndRegister();

        RecipeMaps.MIXER_RECIPES.recipeBuilder()
                .duration(1600).EUt(VA[ZPM])
                .input(dust, bedrock_light_fraction, 1)
                .input(dust, Tritanium, 1)
                .input(dust, Nickel, 1)
                .input(dust, Trinium, 1)
                .input(dust, Neutronium, 1)
                .input(dust, Borax, 1)
                .output(dust, Baryonic_Bedrock_Alloy, 6)
                .buildAndRegister();
    }
}
