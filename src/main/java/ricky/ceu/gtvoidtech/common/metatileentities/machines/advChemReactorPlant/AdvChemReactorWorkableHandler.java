package ricky.ceu.gtvoidtech.common.metatileentities.machines.advChemReactorPlant;

import static gregtech.api.recipes.logic.OverclockingLogic.*;

import org.jetbrains.annotations.NotNull;

import gregtech.api.recipes.recipeproperties.IRecipePropertyStorage;

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;

public class AdvChemReactorWorkableHandler extends VTMultiblockController.VTMultiblockRecipeLogic {

    public AdvChemReactorWorkableHandler(VTMultiblockController tileEntity) {
        super(tileEntity);
    }

    @Override
    protected int[] runOverclockingLogic(@NotNull IRecipePropertyStorage propertyStorage, int recipeEUt,
                                         long maxVoltage, int duration, int amountOC) {
        return standardOverclockingLogic(
                Math.abs(recipeEUt),
                maxVoltage,
                duration,
                amountOC,
                getOverclockingDurationDivisor(),
                getOverclockingVoltageMultiplier());
    }

    @Override
    protected double getOverclockingDurationDivisor() {
        return PERFECT_OVERCLOCK_DURATION_DIVISOR;
    }

    @Override
    protected double getOverclockingVoltageMultiplier() {
        return STANDARD_OVERCLOCK_VOLTAGE_MULTIPLIER;
    }
}
