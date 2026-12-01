package ricky.ceu.gtvoidtech.api.capability.impl;

import gregtech.api.capability.IMultipleTankHandler;
import gregtech.api.capability.impl.SteamMultiblockRecipeLogic;
import gregtech.api.metatileentity.multiblock.ParallelLogicType;
import gregtech.api.metatileentity.multiblock.RecipeMapSteamMultiblockController;
import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.recipes.RecipeMap;
import org.jetbrains.annotations.NotNull;

public class VTSteamMultiWorkable extends SteamMultiblockRecipeLogic {
    public VTSteamMultiWorkable(RecipeMapSteamMultiblockController tileEntity, double conversionRate) {
        super(tileEntity, tileEntity.recipeMap, tileEntity.getSteamFluidTank(), conversionRate);
    }
    public @NotNull ParallelLogicType getParallelLogicType() {
        return ParallelLogicType.APPEND_ITEMS;
    }

    public void applyParallelBonus(@NotNull RecipeBuilder<?> builder) {
        int currentRecipeEU = builder.getEUt();
        int currentRecipeDuration = builder.getDuration() / this.getParallelLimit();
        builder.EUt((int)Math.min((double)32.0F, Math.ceil((double)currentRecipeEU * 1.33))).duration((int)((double)currentRecipeDuration * (double)1.5F));
    }
}
