package ricky.ceu.gtvoidtech.common.metatileentities.machines.quantComp;

import java.util.List;

import org.jetbrains.annotations.NotNull;

import gregtech.api.capability.impl.MultiblockRecipeLogic;
import gregtech.api.recipes.Recipe;
import gregtech.common.ConfigHolder;

import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.QubitGenProperty;

public class QuantumComputerRecipeLogic extends MultiblockRecipeLogic {

    private final VTQuantumComputer controller;

    public QuantumComputerRecipeLogic(VTQuantumComputer controller) {
        super(controller, true);
        this.controller = controller;
    }

    @Override
    public boolean checkRecipe(@NotNull Recipe recipe) {
        if (!super.checkRecipe(recipe)) return false;
        return getFreeQubitSpace() > 0;
    }

    @Override
    public void update() {
        super.update();
        if (controller.getWorld() != null && !controller.getWorld().isRemote && controller.isStructureFormed()) {
            controller.updateBufferStats();
        }
    }

    @Override
    protected void updateRecipeProgress() {
        controller.updateBufferStats();

        if (canRecipeProgress && drawEnergy(recipeEUt, true)) {
            long freeSpace = controller.getMaxQubitCapacity() - controller.getCurrentQubitStored();
            if (freeSpace <= 0) {
                controller.setCurrentQubitPerTick(0);
                return;
            }

            drawEnergy(recipeEUt, false);

            int targetGen = previousRecipe != null ? previousRecipe.getProperty(QubitGenProperty.getInstance(), 0) : 0;
            long totalGen = (long) targetGen * getOverclockMultiplier();

            long remaining = totalGen;
            List<IQubitContainer> outputs = controller.getQubitOutputs();
            if (outputs != null) {
                for (IQubitContainer out : outputs) {
                    if (remaining <= 0) break;
                    long toPush = Math.min(remaining, out.getQubitPerTick());
                    remaining -= out.addQubit(toPush);
                }
            }
            controller.setCurrentQubitPerTick(totalGen - remaining);
            controller.updateBufferStats();

            if (++progressTime > maxProgressTime) {
                completeRecipe();
                controller.setCurrentQubitPerTick(0);
            }
            if (this.hasNotEnoughEnergy) {
                this.hasNotEnoughEnergy = false;
            }
        } else if (recipeEUt > 0) {
            controller.setCurrentQubitPerTick(0);
            if (progressTime >= 2) {
                if (ConfigHolder.machines.recipeProgressLowEnergy) {
                    this.progressTime = 1;
                } else {
                    this.progressTime = Math.max(1, progressTime - 2);
                }
            }
            if (!this.hasNotEnoughEnergy) {
                this.hasNotEnoughEnergy = true;
            }
        }
    }

    private long getFreeQubitSpace() {
        List<IQubitContainer> outputs = controller.getQubitOutputs();
        if (outputs == null || outputs.isEmpty()) return 0;
        long space = 0;
        for (IQubitContainer out : outputs) {
            space += (out.getQubitCapacity() - out.getQubitStored());
        }
        return space;
    }

    private int getOverclockMultiplier() {
        if (previousRecipe == null || previousRecipe.getEUt() <= 0) return 1;
        int ratio = (int) (recipeEUt / previousRecipe.getEUt());
        return Math.max(1, ratio);
    }
}
