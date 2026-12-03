package ricky.ceu.gtvoidtech.recipes.simpleTileEntityRecipes;

import gregtech.loaders.recipe.CraftingComponent;
import gregtech.loaders.recipe.MetaTileEntityLoader;

import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

public class simpleTileEntityRecipe {

    public static void init() {
        // Рецепты разборщиков (LV - UV) по схеме со скриншота:
        // R - Роборука (ROBOT_ARM), C - Микросхема (CIRCUIT), E - Излучатель (EMITTER),
        // H - Корпус машины (HULL), W - Кабель 1x (CABLE)
        MetaTileEntityLoader.registerMachineRecipe(true, VTMetaTileEntities.DISASSEMBLER,
                "RCE",
                "RHE",
                "WCW",
                'R', CraftingComponent.ROBOT_ARM,
                'C', CraftingComponent.CIRCUIT,
                'E', CraftingComponent.CONVEYOR,
                'H', CraftingComponent.HULL,
                'W', CraftingComponent.CABLE);
    }
}
