package ricky.ceu.gtvoidtech.loaders.recipe;

import gregtech.api.GTValues;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;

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
    }
}