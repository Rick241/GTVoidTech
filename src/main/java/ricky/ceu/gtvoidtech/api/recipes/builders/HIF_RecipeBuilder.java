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
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockQualityMultiblockCasing;
import ricky.ceu.gtvoidtech.common.event.VTMaterialQualityHandler;

public class HIF_RecipeBuilder extends RecipeBuilder<HIF_RecipeBuilder> {

    public HIF_RecipeBuilder() {
    }

    public HIF_RecipeBuilder(RecipeBuilder<HIF_RecipeBuilder> recipeBuilder) {
        super(recipeBuilder);
    }

    @Override
    public HIF_RecipeBuilder copy() {
        return new HIF_RecipeBuilder(this);
    }

    public HIF_RecipeBuilder temperature(int temperature) {
        if (temperature < 0) {
            recipeStatus = EnumValidationResult.INVALID;
        }
        this.applyProperty(HIF_TemperatureProperty.getInstance(), temperature);
        return this;
    }

    public HIF_RecipeBuilder pressure(int pressure) {
        if (pressure < 0) {
            recipeStatus = EnumValidationResult.INVALID;
        }
        this.applyProperty(HIF_PressureProperty.getInstance(), pressure);
        return this;
    }

    public HIF_RecipeBuilder quality(int quality) {
        if (quality < 0) {
            recipeStatus = EnumValidationResult.INVALID;
        }
        this.applyProperty(HIF_QualityProperty.getInstance(), quality);
        return this;
    }

    public static ItemStack getCasingWithQuality(VTBlockLargeMultiblockCasing.CasingType type, int count,
                                                 boolean hasQuality) {
        if (type.hasQuality() && type.isQuality() && hasQuality) {
            VTBlockQualityMultiblockCasing.QualityCasingType qType =
                    VTBlockQualityMultiblockCasing.QualityCasingType.byName(type.getName());
            if (qType != null) {
                return new ItemStack(VTMetaBlocks.QUALITY_MULTIBLOCK_CASING, count, qType.ordinal() | 0x08);
            }
        }
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(type, count);
    }

    public HIF_RecipeBuilder inputQualityCasing(VTBlockLargeMultiblockCasing.CasingType type, int count,
                                                boolean requiredQuality) {
        // exact damage match: requiredQuality=true -> только качественные, false -> только обычные
        this.inputs(new GTRecipeItemInput(getCasingWithQuality(type, count, requiredQuality)));
        return this;
    }

    /**
     * Добавляет в рецепт выходной каркас с нужным уровнем качества
     */
    public HIF_RecipeBuilder outputQualityCasing(VTBlockLargeMultiblockCasing.CasingType type, int count,
                                                 boolean outputQuality) {
        this.outputs(getCasingWithQuality(type, count, outputQuality));
        return this;
    }

    /**
     * Входной материал из VTMaterials с проверкой уровня качества (requiredQuality)
     */
    public HIF_RecipeBuilder inputQualityMaterial(OrePrefix prefix, Material material, int count,
                                                  boolean requiredQuality) {
        ItemStack base = OreDictUnifier.get(prefix, material, count);
        ItemStack tagged = VTMaterialQualityHandler.withQuality(base, requiredQuality);
        this.inputs(new GTRecipeItemInput(tagged).setNBTMatchingCondition(
                NBTMatcher.EQUAL_TO,
                NBTCondition.create(NBTTagType.BYTE, VTMaterialQualityHandler.QUALITY_TAG, (byte) (requiredQuality ? 1 : 0))));
        return this;
    }

    /**
     * Выходной материал из VTMaterials с присвоением уровня качества (outputQuality)
     */
    public HIF_RecipeBuilder outputQualityMaterial(OrePrefix prefix, Material material, int count,
                                                   boolean outputQuality) {
        this.outputs(VTMaterialQualityHandler.withQuality(OreDictUnifier.get(prefix, material, count), outputQuality));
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
                this.temperature(((Number) value).intValue());
                return true;
            case HIF_PressureProperty.KEY:
                this.pressure(((Number) value).intValue());
                return true;
            case HIF_QualityProperty.KEY:
                this.quality(((Number) value).intValue());
                return true;
            case HIF_PressureDeviationProperty.KEY:
                this.allowPressureDeviation((Boolean) value);
                return true;
        }
        return super.applyProperty(key, value);
    }
}
