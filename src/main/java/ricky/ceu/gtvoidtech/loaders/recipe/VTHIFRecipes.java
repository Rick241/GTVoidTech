package ricky.ceu.gtvoidtech.loaders.recipe;

import gregtech.api.GTValues;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import gregicality.multiblocks.api.unification.GCYMMaterials;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;

public class VTHIFRecipes {

    public static void init() {
        // 1. HSLA стальной каркас (базовый уровень HIF: давление 600, чистота 80%, темп. 4500K)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(OrePrefix.frameGt, Materials.Steel, 1)
                .input(OrePrefix.plateDense, VTMaterials.HSLA_Steel, 2)
                .circuitMeta(1)
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING, 1))
                .Pressure(600)
                .Quality(80)
                .Temperature(4500)
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        // 2. Устойчивый изоляционный каркас из оксида алюминия (давление 750, чистота 85%, темп. 4500K)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(OrePrefix.frameGt, Materials.StainlessSteel, 1)
                .input(OrePrefix.dust, VTMaterials.Aluminum_oxide, 12)
                .circuitMeta(1)
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.ALUMINA_ISOLATING_CASING, 1))
                .Pressure(750)
                .Quality(85)
                .Temperature(4500)
                .duration(240)
                .EUt(GTValues.VA[GTValues.IV])
                .buildAndRegister();

        // 3. Сверхпрочный каркас Марагеновой стали 300 (давление 850, чистота 90%, темп. 5400K — Naquadah катушки)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(OrePrefix.frameGt, GCYMMaterials.MaragingSteel300, 1)
                .input(OrePrefix.plateDouble, GCYMMaterials.MaragingSteel300, 4)
                .circuitMeta(1)
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL, 1))
                .Pressure(850)
                .Quality(90)
                .Temperature(5400)
                .duration(300)
                .EUt(GTValues.VA[GTValues.LuV])
                .buildAndRegister();

        // 4. Каркас Хастеллой X (давление 950, чистота 95%, темп. 7200K — Trinium катушки)
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(OrePrefix.frameGt, GCYMMaterials.HastelloyX, 1)
                .input(OrePrefix.plateDouble, GCYMMaterials.HastelloyX, 4)
                .circuitMeta(1)
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.HASTELLOY_X_CASING, 1))
                .Pressure(950)
                .Quality(95)
                .Temperature(7200)
                .duration(360)
                .EUt(GTValues.VA[GTValues.ZPM])
                .buildAndRegister();
    }
}
