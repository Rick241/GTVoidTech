package ricky.ceu.gtvoidtech.api.recipes.builders;

import gregtech.api.recipes.ingredients.GTRecipeItemInput;
import gregtech.api.recipes.ingredients.nbtmatch.NBTCondition;
import gregtech.api.recipes.ingredients.nbtmatch.NBTMatcher;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.jetbrains.annotations.NotNull;

import gregtech.api.recipes.Recipe;
import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.util.EnumValidationResult;

import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_PressureProperty;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_QualityProperty;
import ricky.ceu.gtvoidtech.api.recipes.properties.HIF_TemperatureProperty;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;

public class HIF_RecipeBuilder extends RecipeBuilder<HIF_RecipeBuilder> {

    public HIF_RecipeBuilder() {}


    public HIF_RecipeBuilder(RecipeBuilder<HIF_RecipeBuilder> recipeBuilder) {
        super(recipeBuilder);
    }

    @Override
    public HIF_RecipeBuilder copy() {
        return new HIF_RecipeBuilder(this);
    }

    public boolean applyProperty(@NotNull String key, Object value) {
        switch (key) {
            case HIF_TemperatureProperty.KEY -> {
                this.Temperature(((Number) value).intValue());
                return true;
            }
            case HIF_PressureProperty.KEY -> {
                this.Pressure(((Number) value).intValue());
                return true;
            }
            case HIF_QualityProperty.KEY -> {
                this.Quality(((Number) value).intValue());
                return true;
            }
        }
        return super.applyProperty(key, value);
    }

    public HIF_RecipeBuilder Temperature(int temperature) {
        if (temperature < 0) {
            recipeStatus = EnumValidationResult.INVALID;
        }
        this.applyProperty(HIF_TemperatureProperty.getInstance(), temperature);
        return this;
    }

    public HIF_RecipeBuilder Pressure(int pressure) {
        if (pressure < 0) {
            recipeStatus = EnumValidationResult.INVALID;
        }
        this.applyProperty(HIF_PressureProperty.getInstance(), pressure);
        return this;
    }

    public HIF_RecipeBuilder Quality(int quality) {
        if (quality < 0) {
            recipeStatus = EnumValidationResult.INVALID;
        }
        this.applyProperty(HIF_QualityProperty.getInstance(), quality);
        return this;
    }

    public static ItemStack getCasingWithQuality(VTBlockLargeMultiblockCasing.CasingType type, int count, int quality) {
        ItemStack stack = VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(type, count);
        if (type.usesQuality()) {
            NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
            tag.setInteger("Quality", quality);
            stack.setTagCompound(tag);
        }
        return stack;
    }
    public HIF_RecipeBuilder inputQualityCasing(VTBlockLargeMultiblockCasing.CasingType type, int count, int requiredQuality) {
        ItemStack stack = getCasingWithQuality(type, count, requiredQuality);
        if (requiredQuality == 0) {
            // Принимаем как каркас без NBT, так и с Quality == 0 (и запрещаем Quality > 0)
            this.inputs(new GTRecipeItemInput(stack).setNBTMatchingCondition(
                    NBTMatcher.ANY,
                    NBTCondition.create(NBTCondition.ANY.tagType, "Quality", 1L)
            ));
        } else {
            this.inputs(new GTRecipeItemInput(stack).setNBTMatchingCondition(
                    NBTMatcher.EQUAL_TO,
                    NBTCondition.create(NBTCondition.ANY.tagType, "Quality", (long) requiredQuality)
            ));
        }
        return this;
    }

    /**
     * Добавляет в рецепт выходной каркас с нужным уровнем качества
     */
    public HIF_RecipeBuilder outputQualityCasing(VTBlockLargeMultiblockCasing.CasingType type, int count, int outputQuality) {
        this.outputs(getCasingWithQuality(type, count, outputQuality));
        return this;
    }
}
