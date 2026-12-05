package ricky.ceu.gtvoidtech.recipes.assemblerRecipes;

import gregicality.multiblocks.api.unification.GCYMMaterials;
import gregtech.api.GTValues;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.api.unification.ore.OrePrefix;
import ricky.ceu.gtvoidtech.api.recipes.builders.HIF_RecipeBuilder;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import gregtech.api.GTValues;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.common.blocks.BlockMachineCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.items.MetaItems;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockUniqueCasings;
import static gregtech.api.GTValues.IV;
import static gregtech.api.GTValues.VA;

public class assemblerRecipes {
    public static void init() {
        //Сборка HSLA Стального каркаса
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, VTMaterials.HSLA_Steel, 1)
                .input(OrePrefix.plate, VTMaterials.HSLA_Steel, 6)
                .input(OrePrefix.screw, VTMaterials.HSLA_Steel, 64)
                .circuitMeta(6)
                .outputs(HIF_RecipeBuilder.getCasingWithQuality(VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING, 1, 0))
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        //Сборка Устойчивого изоляционного каркаса из оксида алюминия
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, VTMaterials.Aluminum_oxide, 1)
                .input(OrePrefix.plate, VTMaterials.Aluminum_oxide, 6)
                .input(OrePrefix.screw, VTMaterials.Aluminum_oxide, 64)
                .circuitMeta(6)
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.ALUMINA_ISOLATING_CASING, 1))
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        //Сборка Каркаса Марагеновой Стали
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, GCYMMaterials.MaragingSteel300, 1)
                .input(OrePrefix.plate, GCYMMaterials.MaragingSteel300, 6)
                .input(OrePrefix.screw, GCYMMaterials.MaragingSteel300, 64)
                .circuitMeta(6)
                .outputs(HIF_RecipeBuilder.getCasingWithQuality(VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL, 1,0))
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        //Сборка Каркаса Хастеллой-X
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, GCYMMaterials.HastelloyX, 1)
                .input(OrePrefix.plate, GCYMMaterials.HastelloyX,6)
                .input(OrePrefix.screw, GCYMMaterials.HastelloyX, 64)
                .circuitMeta(6)
                .outputs(HIF_RecipeBuilder.getCasingWithQuality(VTBlockLargeMultiblockCasing.CasingType.HASTELLOY_X_CASING, 1, 0))
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        //Сборка Контроллера Изостатической Прессовой Печи
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, VTMaterials.Aluminum_oxide,1)
                .input(OrePrefix.circuit, MarkerMaterials.Tier.IV, 1)
                .inputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.ALUMINA_ISOLATING_CASING,1))
                .output(VTMetaTileEntities.HOT_ISOSTATIC_FURNACE)
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

        // 1. Блок Нагнетателя давления (HYDRAULIC_PRESS)
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.plate, Materials.StainlessSteel, 6)
                .input(OrePrefix.plate, Materials.Steel, 2)
                .inputs(MetaBlocks.MACHINE_CASING.getItemVariant(BlockMachineCasing.MachineCasingType.IV, 1))
                .circuitMeta(1)
                .outputs(VTMetaBlocks.UNIQUE_CASINGS.getItemVariant(
                        VTBlockUniqueCasings.CasingType.HYDRAULIC_PRESS, 1))
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();

// 2. Труба Нагнетателя давления (PRESS_PIPE — низкое качество, Quality = 0)
        ItemStack poorPressPipe = VTMetaBlocks.UNIQUE_CASINGS.getItemVariant(
                VTBlockUniqueCasings.CasingType.PRESS_PIPE, 1);
        NBTTagCompound pipeTag = new NBTTagCompound();
        pipeTag.setInteger("Quality", 0);
        poorPressPipe.setTagCompound(pipeTag);

        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.plate, Materials.StainlessSteel, 2)
                .inputs(MetaItems.ELECTRIC_PISTON_IV.getStackForm())
                .inputs(MetaBlocks.MACHINE_CASING.getItemVariant(BlockMachineCasing.MachineCasingType.IV, 1))
                .circuitMeta(2)
                .outputs(poorPressPipe)
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();
    }
}
