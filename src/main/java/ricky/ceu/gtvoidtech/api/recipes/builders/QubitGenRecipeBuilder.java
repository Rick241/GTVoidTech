package ricky.ceu.gtvoidtech.api.recipes.builders;

import org.jetbrains.annotations.NotNull;

import gregtech.api.recipes.Recipe;
import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.util.EnumValidationResult;
import gregtech.api.util.GTLog;

import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.QubitGenProperty;

public class QubitGenRecipeBuilder extends RecipeBuilder<QubitGenRecipeBuilder> {

    public QubitGenRecipeBuilder() {}

    public QubitGenRecipeBuilder(Recipe recipe, RecipeMap<QubitGenRecipeBuilder> recipeMap) {
        super(recipe, recipeMap);
    }

    public QubitGenRecipeBuilder(QubitGenRecipeBuilder recipeBuilder) {
        super(recipeBuilder);
    }

    @Override
    public QubitGenRecipeBuilder copy() {
        return new QubitGenRecipeBuilder(this);
    }

    public QubitGenRecipeBuilder qubitGen(int qubitPerTick) {
        if (qubitPerTick <= 0) {
            GTLog.logger.error("Qubit generation per tick cannot be less than or equal to 0", new IllegalArgumentException());
            this.recipeStatus = EnumValidationResult.INVALID;
        }
        this.applyProperty(QubitGenProperty.getInstance(), qubitPerTick);
        return this;
    }

    public int getQubitGen() {
        return this.recipePropertyStorage == null ? 0 :
                this.recipePropertyStorage.getRecipePropertyValue(QubitGenProperty.getInstance(), 0);
    }
}
