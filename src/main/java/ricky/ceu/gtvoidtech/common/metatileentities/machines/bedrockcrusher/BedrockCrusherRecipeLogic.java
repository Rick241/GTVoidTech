package ricky.ceu.gtvoidtech.common.metatileentities.machines.bedrockcrusher;

import javax.annotation.Nonnull;

import gregtech.api.recipes.recipeproperties.IRecipePropertyStorage;

import gregicality.multiblocks.api.capability.impl.GCYMMultiblockRecipeLogic;

public class BedrockCrusherRecipeLogic extends GCYMMultiblockRecipeLogic {

    private final VTBedrockCrusher controller;
    private int motorTier = 0;

    public BedrockCrusherRecipeLogic(VTBedrockCrusher controller) {
        super(controller);
        this.controller = controller;
    }

    public void setMotorTier(int motorTier) {
        this.motorTier = motorTier;
    }

    public int getMotorTier() {
        return motorTier;
    }

    @Override
    protected void modifyOverclockPre(@Nonnull int[] values, @Nonnull IRecipePropertyStorage storage) {
        super.modifyOverclockPre(values, storage);
        if (motorTier > 0) {
            values[1] = Math.max(1, (int) Math.round(values[1] * Math.pow(0.90, motorTier)));
            values[0] = Math.max(1, (int) Math.round(values[0] * Math.pow(1.05, motorTier)));
        }
    }

    @Override
    protected void completeRecipe() {
        super.completeRecipe();
        controller.onRecipeCompleted();
    }
}
