package ricky.ceu.gtvoidtech.loaders.recipe;

import static gregtech.api.unification.ore.OrePrefix.ingotHot;

import gregtech.api.GTValues;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;

public class VTHIFRecipes {

    public static void init() {
        // 1. Прокаливание HSLA каркаса (Качество 0 -> Качество 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING, 1, false)
                .circuitMeta(1)
                .outputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING, 1, true)
                .pressure(600)
                .quality(40)
                .temperature(4500)
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        // 2. Прокаливание каркаса из Марагеновой стали 300 (Качество 0 -> Качество 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL, 1, false)
                .circuitMeta(1)
                .outputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL, 1, true)
                .pressure(850)
                .quality(90)
                .temperature(5400)
                .duration(300)
                .EUt(GTValues.VA[GTValues.LuV])
                .buildAndRegister();

        // 3. Прокаливание каркаса Хастеллой X (Качество 0 -> Качество 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.HASTELLOY_X_CASING, 1, false)
                .circuitMeta(1)
                .outputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.HASTELLOY_X_CASING, 1, true)
                .pressure(950)
                .quality(95)
                .temperature(7200)
                .duration(360)
                .EUt(GTValues.VA[GTValues.ZPM])
                .buildAndRegister();

        // Прокаливание пластины HSLA стали (Quality 0 -> Quality 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityMaterial(OrePrefix.plate, VTMaterials.HSLA_Steel, 1, false)
                .circuitMeta(2)
                .outputQualityMaterial(OrePrefix.plate, VTMaterials.HSLA_Steel, 1, true)
                .pressure(150)
                .quality(80)
                .temperature(4500)
                .allowPressureDeviation(true)
                .duration(120)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        // Прокаливание слитка Пермендюра (Quality 0 -> Quality 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityMaterial(OrePrefix.ingot, VTMaterials.Permendur, 1, false)
                .circuitMeta(2)
                .outputQualityMaterial(OrePrefix.ingot, VTMaterials.Permendur, 1, true)
                .pressure(400)
                .quality(90)
                .temperature(5400)
                .allowPressureDeviation(true)
                .duration(160)
                .EUt(GTValues.VA[GTValues.IV])
                .buildAndRegister();

        // Спекание пластины Карбида кремния (Quality 0 -> Quality 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityMaterial(OrePrefix.plate, VTMaterials.SiliconCarbide, 1, false)
                .circuitMeta(2)
                .outputQualityMaterial(OrePrefix.plate, VTMaterials.SiliconCarbide, 1, true)
                .pressure(700)
                .quality(95)
                .temperature(7200)
                .allowPressureDeviation(true)
                .duration(200)
                .EUt(GTValues.VA[GTValues.LuV])
                .buildAndRegister();

        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(OrePrefix.dust, VTMaterials.Baryonic_Bedrock_Alloy, 1)
                .fluidInputs(Materials.Helium.getFluid(1000))
                .circuitMeta(1)
                .outputQualityMaterial(ingotHot, VTMaterials.Baryonic_Bedrock_Alloy, 1, true)
                .pressure(1000)
                .quality(100)
                .temperature(10800)
                .allowPressureDeviation(true)
                .duration(20000)
                .EUt(GTValues.VA[GTValues.UHV])
                .buildAndRegister();
    }
}
