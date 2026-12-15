package ricky.ceu.gtvoidtech.api.recipes.builders;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.jetbrains.annotations.NotNull;

import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.recipes.ingredients.GTRecipeItemInput;
import gregtech.api.recipes.ingredients.nbtmatch.*;
import gregtech.api.recipes.ingredients.nbtmatch.NBTCondition;
import gregtech.api.recipes.ingredients.nbtmatch.NBTMatcher;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.api.util.EnumValidationResult;

import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_PressureDeviationProperty;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_PressureProperty;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_QualityProperty;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.HIF_TemperatureProperty;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.event.VTMaterialQualityHandler;

public class HIF_RecipeBuilder extends RecipeBuilder<HIF_RecipeBuilder> {

    public HIF_RecipeBuilder() {}

    public HIF_RecipeBuilder(RecipeBuilder<HIF_RecipeBuilder> recipeBuilder) {
        super(recipeBuilder);
    }

    @Override
    public HIF_RecipeBuilder copy() {
        return new HIF_RecipeBuilder(this);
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

    public HIF_RecipeBuilder inputQualityCasing(VTBlockLargeMultiblockCasing.CasingType type, int count,
                                                int requiredQuality) {
        ItemStack stack = getCasingWithQuality(type, count, requiredQuality);
        if (requiredQuality == 0) {
            // Принимаем как каркас без NBT, так и с Quality == 0 (и запрещаем Quality > 0)
            this.inputs(new GTRecipeItemInput(stack).setNBTMatchingCondition(
                    NBTMatcher.ANY,
                    NBTCondition.create(NBTTagType.NUMBER, "Quality", 1L)));
        } else {
            this.inputs(new GTRecipeItemInput(stack).setNBTMatchingCondition(
                    NBTMatcher.EQUAL_TO,
                    NBTCondition.create(NBTTagType.NUMBER, "Quality", (long) requiredQuality)));
        }
        return this;
    }

    /**
     * Добавляет в рецепт выходной каркас с нужным уровнем качества
     */
    public HIF_RecipeBuilder outputQualityCasing(VTBlockLargeMultiblockCasing.CasingType type, int count,
                                                 int outputQuality) {
        this.outputs(getCasingWithQuality(type, count, outputQuality));
        return this;
    }

    /**
     * Входной материал из VTMaterials с проверкой уровня качества (requiredQuality)
     */
    public HIF_RecipeBuilder inputQualityMaterial(OrePrefix prefix, Material material, int count, int requiredQuality) {
        ItemStack base = OreDictUnifier.get(prefix, material, count);
        ItemStack tagged = VTMaterialQualityHandler.withQuality(base, requiredQuality);

        if (requiredQuality == 0) {
            this.inputs(new GTRecipeItemInput(tagged).setNBTMatchingCondition(
                    NBTMatcher.LESS_THAN_OR_EQUAL_TO,
                    NBTCondition.create(NBTTagType.NUMBER, VTMaterialQualityHandler.QUALITY_TAG, 0L)));
        } else {
            this.inputs(new GTRecipeItemInput(tagged).setNBTMatchingCondition(
                    NBTMatcher.EQUAL_TO,
                    NBTCondition.create(NBTTagType.NUMBER, VTMaterialQualityHandler.QUALITY_TAG,
                            (long) requiredQuality)));
        }
        return this;
    }

    /**
     * Выходной материал из VTMaterials с присвоением уровня качества (outputQuality)
     */
    public HIF_RecipeBuilder outputQualityMaterial(OrePrefix prefix, Material material, int count, int outputQuality) {
        ItemStack base = OreDictUnifier.get(prefix, material, count);
        this.outputs(VTMaterialQualityHandler.withQuality(base, outputQuality));
        return this;
    }

    public HIF_RecipeBuilder allowPressureDeviation(boolean allow) {
        this.applyProperty(HIF_PressureDeviationProperty.getInstance(), allow);
        return this;
    }

    @Override
    public boolean applyProperty(@NotNull String key, Object value) {
        switch (key) {
            case HIF_TemperatureProperty.KEY:
                this.Temperature(((Number) value).intValue());
                return true;
            case HIF_PressureProperty.KEY:
                this.Pressure(((Number) value).intValue());
                return true;
            case HIF_QualityProperty.KEY:
                this.Quality(((Number) value).intValue());
                return true;
            case HIF_PressureDeviationProperty.KEY:
                this.allowPressureDeviation((Boolean) value);
                return true;
        }
        return super.applyProperty(key, value);
    }
}
