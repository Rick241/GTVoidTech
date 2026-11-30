package ricky.ceu.gtvoidtech.recipes;

import ricky.ceu.gtvoidtech.recipes.alloyblast.alloyBlastRecipes;
import ricky.ceu.gtvoidtech.recipes.casingsRecipes.CasingRecipes;
import ricky.ceu.gtvoidtech.recipes.chainRecipes.chainBedrockRecipe;
import ricky.ceu.gtvoidtech.recipes.chainRecipes.chainQuantTonnelSMDTransistor;
import ricky.ceu.gtvoidtech.recipes.mixer.mixerRecipes;

public class VTRecipes {

    public static void init() {
        alloyBlastRecipes.init();
        CasingRecipes.init();
        chainBedrockRecipe.init();
        chainQuantTonnelSMDTransistor.init();
        //mixerRecipes.init();
    }
}
