package ricky.ceu.gtvoidtech.loaders.recipe;

import gregtech.api.GTValues;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;

import static gregtech.api.unification.material.Materials.Helium;
import static gregtech.api.unification.material.info.MaterialIconType.gas;
import static gregtech.api.unification.ore.OrePrefix.ingotHot;

public class VTHIFRecipes {

    public static void init() {
        // 1. Прокаливание HSLA каркаса (Качество 0 -> Качество 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING, 1, 0)
                .circuitMeta(1)
                .outputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING, 1, 1)
                .Pressure(600)
                .Quality(40)
                .Temperature(4500)
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        // 2. Прокаливание каркаса из Марагеновой стали 300 (Качество 0 -> Качество 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL, 1, 0)
                .circuitMeta(1)
                .outputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL, 1, 1)
                .Pressure(850)
                .Quality(90)
                .Temperature(5400)
                .duration(300)
                .EUt(GTValues.VA[GTValues.LuV])
                .buildAndRegister();

        // 3. Прокаливание каркаса Хастеллой X (Качество 0 -> Качество 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.HASTELLOY_X_CASING, 1, 0)
                .circuitMeta(1)
                .outputQualityCasing(VTBlockLargeMultiblockCasing.CasingType.HASTELLOY_X_CASING, 1, 1)
                .Pressure(950)
                .Quality(95)
                .Temperature(7200)
                .duration(360)
                .EUt(GTValues.VA[GTValues.ZPM])
                .buildAndRegister();

        // Прокаливание пластины HSLA стали (Quality 0 -> Quality 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityMaterial(OrePrefix.plate, VTMaterials.HSLA_Steel, 1, 0)
                .circuitMeta(2)
                .outputQualityMaterial(OrePrefix.plate, VTMaterials.HSLA_Steel, 1, 1)
                .Pressure(150)
                .Quality(80)
                .Temperature(4500)
                .allowPressureDeviation(true)
                .duration(120)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        // Прокаливание слитка Пермендюра (Quality 0 -> Quality 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityMaterial(OrePrefix.ingot, VTMaterials.Permendur, 1, 0)
                .circuitMeta(2)
                .outputQualityMaterial(OrePrefix.ingot, VTMaterials.Permendur, 1, 1)
                .Pressure(400)
                .Quality(90)
                .Temperature(5400)
                .allowPressureDeviation(true)
                .duration(160)
                .EUt(GTValues.VA[GTValues.IV])
                .buildAndRegister();

        // Спекание пластины Карбида кремния (Quality 0 -> Quality 1)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputQualityMaterial(OrePrefix.plate, VTMaterials.SiliconCarbide, 1, 0)
                .circuitMeta(2)
                .outputQualityMaterial(OrePrefix.plate, VTMaterials.SiliconCarbide, 1, 1)
                .Pressure(700)
                .Quality(95)
                .Temperature(7200)
                .allowPressureDeviation(true)
                .duration(200)
                .EUt(GTValues.VA[GTValues.LuV])
                .buildAndRegister();

        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(OrePrefix.dust, VTMaterials.Baryonic_Bedrock_Alloy,1)
                .fluidInputs(Materials.Helium.getFluid(1000))
                .circuitMeta(1)
                .outputQualityMaterial(ingotHot, VTMaterials.Baryonic_Bedrock_Alloy, 1, 100)
                .Pressure(1000)
                .Quality(100)
                .Temperature(10800)
                .allowPressureDeviation(true)
                .duration(20000)
                .EUt(GTValues.VA[GTValues.UHV])
                .buildAndRegister();
    }
}
