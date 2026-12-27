package ricky.ceu.gtvoidtech.common.metatileentities.machines.hif;

import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

import gregtech.api.recipes.Recipe;

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_PressureProperty;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_QualityProperty;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_TemperatureProperty;

public class HIFRecipeLogic extends VTMultiblockController.VTMultiblockRecipeLogic {

    private final VTHotIsostaticFurnace controller;
    private boolean ruinOutputsThisCycle = false;

    public HIFRecipeLogic(VTHotIsostaticFurnace controller) {
        super(controller);
        this.controller = controller;
    }

    @Override
    protected void setupRecipe(Recipe recipe) {
        super.setupRecipe(recipe);
        this.ruinOutputsThisCycle = false;

        HIFChamberHandler chamber = controller.getChamber();
        World world = controller.getWorld();

        // 1. Скидка на EU, если катушка выше требуемой температуры рецепта
        if (recipe.hasProperty(HIF_TemperatureProperty.getInstance())) {
            int reqTemp = recipe.getProperty(HIF_TemperatureProperty.getInstance(), HIFChamberHandler.AMBIENT_TEMP);
            if (chamber.getCoilTemperature() > reqTemp) {
                int bonusTiers = (chamber.getCoilTemperature() - reqTemp) / 900;
                double discount = Math.max(0.60, 1.0 - bonusTiers * 0.05);
                this.recipeEUt = Math.max(1, (int) Math.round(this.recipeEUt * discount));
            }
        }

        // 2. Расчёт риска при отклонении давления
        if (recipe.hasProperty(HIF_PressureProperty.getInstance()) && world != null && !world.isRemote) {
            int reqP = recipe.getProperty(HIF_PressureProperty.getInstance(), 5);
            double diffRatio = Math.abs(chamber.getCurrentPressure() - reqP) / (double) Math.max(1, reqP);

            if (diffRatio > 0.10) {
                // Сильное отклонение (>10%): шанс 30% разрушить предмет и прервать рецепт
                if (world.rand.nextFloat() < 0.30f) {
                    world.playSound(null, controller.getPos(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.BLOCKS,
                            1.0f, 0.8f);
                    this.invalidate();
                }
            } else if (diffRatio >= 0.05) {
                // Небольшое отклонение (5% - 10%): шанс 80% испортить выходной продукт
                if (world.rand.nextFloat() < 0.80f) {
                    this.ruinOutputsThisCycle = true;
                }
            }
        }
    }

    @Override
    protected void updateRecipeProgress() {
        if (canRecipeProgress && drawEnergy(recipeEUt, true) && previousRecipe != null) {
            HIFChamberHandler chamber = controller.getChamber();
            int requiredQuality = previousRecipe.hasProperty(HIF_QualityProperty.getInstance()) ?
                    previousRecipe.getProperty(HIF_QualityProperty.getInstance(), 80) : chamber.getMaxPurity();

            if (chamber.getPurity() < requiredQuality) {
                this.invalidate();
                return;
            }
        }
        super.updateRecipeProgress();
    }

    @Override
    protected void completeRecipe() {
        if (this.ruinOutputsThisCycle) {
            if (this.itemOutputs != null) this.itemOutputs.clear();
            if (this.fluidOutputs != null) this.fluidOutputs.clear();
            this.ruinOutputsThisCycle = false;
        }
        super.completeRecipe();
        controller.getChamber().onRecipeCompleted();
    }
}
