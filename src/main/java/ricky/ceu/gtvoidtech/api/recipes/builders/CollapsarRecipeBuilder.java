package ricky.ceu.gtvoidtech.api.recipes.builders;

import javax.annotation.Nonnull;

import org.apache.commons.lang3.builder.ToStringBuilder;

import gregtech.api.recipes.Recipe;
import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.util.EnumValidationResult;

import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.SingularityMassProperty;
import ricky.ceu.gtvoidtech.api.util.GTVTLog;

public class CollapsarRecipeBuilder extends RecipeBuilder<CollapsarRecipeBuilder> {

    public CollapsarRecipeBuilder() {}

    public CollapsarRecipeBuilder(Recipe recipe, RecipeMap<CollapsarRecipeBuilder> recipeMap) {
        super(recipe, recipeMap);
    }

    public CollapsarRecipeBuilder(RecipeBuilder<CollapsarRecipeBuilder> recipeBuilder) {
        super(recipeBuilder);
    }

    @Override
    public CollapsarRecipeBuilder copy() {
        return new CollapsarRecipeBuilder(this);
    }

    @Override
    public boolean applyProperty(@Nonnull String key, Object value) {
        if (key.equals(SingularityMassProperty.KEY)) {
            this.singularityMass(((Number) value).doubleValue());
            return true;
        }
        return super.applyProperty(key, value);
    }

    /**
     * Задаёт минимальную требуемую массу чёрной дыры в процентах (%) для запуска рецепта.
     */
    public CollapsarRecipeBuilder singularityMass(double massPercent) {
        if (massPercent < 100.0) {
            GTVTLog.logger.error("Singularity Mass cannot be less than 100% (black hole not formed)!",
                    new IllegalArgumentException());
            recipeStatus = EnumValidationResult.INVALID;
        }
        this.applyProperty(SingularityMassProperty.getInstance(), massPercent);
        return this;
    }

    public double getSingularityMass() {
        return this.recipePropertyStorage == null ? 100.0 :
                this.recipePropertyStorage.getRecipePropertyValue(SingularityMassProperty.getInstance(), 100.0);
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .appendSuper(super.toString())
                .append(SingularityMassProperty.getInstance().getKey(), getSingularityMass())
                .toString();
    }
}
