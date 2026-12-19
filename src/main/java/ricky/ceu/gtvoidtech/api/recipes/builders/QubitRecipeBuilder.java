package ricky.ceu.gtvoidtech.api.recipes.builders;

import gregtech.api.recipes.Recipe;
import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.util.EnumValidationResult;
import gregtech.api.util.GTLog;

import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.QubitProperty;

public class QubitRecipeBuilder extends RecipeBuilder<QubitRecipeBuilder> {

    public QubitRecipeBuilder() {}

    public QubitRecipeBuilder(Recipe recipe, RecipeMap<QubitRecipeBuilder> recipeMap) {
        super(recipe, recipeMap);
    }

    public QubitRecipeBuilder(QubitRecipeBuilder recipeBuilder) {
        super(recipeBuilder);
    }

    @Override
    public QubitRecipeBuilder copy() {
        return new QubitRecipeBuilder(this);
    }

    public QubitRecipeBuilder qubits(int qubitsPerTick) {
        if (qubitsPerTick <= 0) {
            GTLog.logger.error("Required qubits per tick cannot be less than or equal to 0",
                    new IllegalArgumentException());
            this.recipeStatus = EnumValidationResult.INVALID;
        }
        this.applyProperty(QubitProperty.getInstance(), qubitsPerTick);
        return this;
    }

    public int getQubits() {
        return this.recipePropertyStorage == null ? 0 :
                this.recipePropertyStorage.getRecipePropertyValue(QubitProperty.getInstance(), 0);
    }
}
