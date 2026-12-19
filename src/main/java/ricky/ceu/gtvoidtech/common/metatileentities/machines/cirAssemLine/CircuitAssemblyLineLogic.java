package ricky.ceu.gtvoidtech.common.metatileentities.machines.cirAssemLine;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.NotNull;

import gregtech.api.capability.impl.MultiblockRecipeLogic;
import gregtech.api.recipes.Recipe;

import ricky.ceu.gtvoidtech.api.util.CircuitImprintHelper;

public class CircuitAssemblyLineLogic extends MultiblockRecipeLogic {

    private final VTCircuitAssemblyLine controller;

    public CircuitAssemblyLineLogic(VTCircuitAssemblyLine controller) {
        super(controller, true);
        this.controller = controller;
    }

    @Override
    public boolean checkRecipe(@NotNull Recipe recipe) {
        ItemStack imprint = controller.getImprintStack();
        if (imprint.isEmpty() || recipe.getOutputs().isEmpty()) {
            return false;
        }
        if (!CircuitImprintHelper.matchesCircuit(imprint, recipe.getOutputs().get(0))) {
            return false;
        }
        return super.checkRecipe(recipe);
    }
}
