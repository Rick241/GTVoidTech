package ricky.ceu.gtvoidtech.recipes.assemblerRecipes;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import gregtech.api.GTValues;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.common.blocks.BlockMachineCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.items.MetaItems;

import gregicality.multiblocks.api.unification.GCYMMaterials;

import ricky.ceu.gtvoidtech.api.recipes.builders.HIF_RecipeBuilder;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockUniqueCasings;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockWireCoil;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.ASSEMBLER_RECIPES;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.foil;
import static gregtech.api.unification.ore.OrePrefix.wireFine;
import static gregtech.common.items.MetaItems.QUBIT_CENTRAL_PROCESSING_UNIT;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

public class assemblerRecipes {

    public static void init() {
        // Сборка HSLA Стального каркаса
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, VTMaterials.HSLA_Steel, 1)
                .input(OrePrefix.plate, VTMaterials.HSLA_Steel, 6)
                .input(OrePrefix.screw, VTMaterials.HSLA_Steel, 64)
                .circuitMeta(6)
                .outputs(HIF_RecipeBuilder
                        .getCasingWithQuality(VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING, 1, 0))
                .duration(200)
                .EUt(VA[GTValues.EV])
                .buildAndRegister();

        // Сборка Устойчивого изоляционного каркаса из оксида алюминия
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, VTMaterials.Aluminum_oxide, 1)
                .input(OrePrefix.plate, VTMaterials.Aluminum_oxide, 6)
                .input(OrePrefix.screw, VTMaterials.Aluminum_oxide, 64)
                .circuitMeta(6)
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.ALUMINA_ISOLATING_CASING, 1))
                .duration(200)
                .EUt(VA[GTValues.EV])
                .buildAndRegister();

        // Сборка Каркаса Марагеновой Стали
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, GCYMMaterials.MaragingSteel300, 1)
                .input(OrePrefix.plate, GCYMMaterials.MaragingSteel300, 6)
                .input(OrePrefix.screw, GCYMMaterials.MaragingSteel300, 64)
                .circuitMeta(6)
                .outputs(HIF_RecipeBuilder.getCasingWithQuality(VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL,
                        1, 0))
                .duration(200)
                .EUt(VA[GTValues.EV])
                .buildAndRegister();

        // Сборка Каркаса Хастеллой-X
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, GCYMMaterials.HastelloyX, 1)
                .input(OrePrefix.plate, GCYMMaterials.HastelloyX, 6)
                .input(OrePrefix.screw, GCYMMaterials.HastelloyX, 64)
                .circuitMeta(6)
                .outputs(HIF_RecipeBuilder
                        .getCasingWithQuality(VTBlockLargeMultiblockCasing.CasingType.HASTELLOY_X_CASING, 1, 0))
                .duration(200)
                .EUt(VA[GTValues.EV])
                .buildAndRegister();

        // Сборка Контроллера Изостатической Прессовой Печи
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, VTMaterials.Aluminum_oxide, 1)
                .input(OrePrefix.circuit, MarkerMaterials.Tier.IV, 1)
                .inputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.ALUMINA_ISOLATING_CASING, 1))
                .output(VTMetaTileEntities.HOT_ISOSTATIC_FURNACE)
                .duration(200)
                .EUt(VA[GTValues.EV])
                .buildAndRegister();

        // 1. Блок Нагнетателя давления (HYDRAULIC_PRESS)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.plate, Materials.StainlessSteel, 6)
                .input(OrePrefix.plate, Materials.Steel, 2)
                .inputs(MetaBlocks.MACHINE_CASING.getItemVariant(BlockMachineCasing.MachineCasingType.IV, 1))
                .circuitMeta(1)
                .outputs(VTMetaBlocks.UNIQUE_CASINGS.getItemVariant(
                        VTBlockUniqueCasings.CasingType.HYDRAULIC_PRESS, 1))
                .duration(200)
                .EUt(VA[GTValues.EV])
                .buildAndRegister();

        // 2. Труба Нагнетателя давления (PRESS_PIPE — низкое качество, Quality = 0)
        ItemStack poorPressPipe = VTMetaBlocks.UNIQUE_CASINGS.getItemVariant(
                VTBlockUniqueCasings.CasingType.PRESS_PIPE, 1);
        NBTTagCompound pipeTag = new NBTTagCompound();
        pipeTag.setInteger("Quality", 0);
        poorPressPipe.setTagCompound(pipeTag);

        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.plate, Materials.StainlessSteel, 2)
                .inputs(MetaItems.ELECTRIC_PISTON_IV.getStackForm())
                .inputs(MetaBlocks.MACHINE_CASING.getItemVariant(BlockMachineCasing.MachineCasingType.IV, 1))
                .circuitMeta(2)
                .outputs(poorPressPipe)
                .duration(200)
                .EUt(VA[GTValues.EV])
                .buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.plate, VTMaterials.HSLA_Steel, 4)
                .input(OrePrefix.ring, Materials.Rubber, 2)
                .inputs(MetaItems.FLUID_CELL.getStackForm())
                .circuitMeta(1)
                .outputs(VTMetaItems.SEALED_STEEL_CANISTER.getStackForm())
                .duration(100)
                .EUt(VA[GTValues.HV])
                .buildAndRegister();

        // 2. Карбид-вольфрамовый криоконтейнер (16 000 mB)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.plate, Materials.TungstenCarbide, 4)
                .input(OrePrefix.ring, Materials.SiliconeRubber, 4)
                .inputs(VTMetaItems.SEALED_STEEL_CANISTER.getStackForm())
                .circuitMeta(1)
                .outputs(VTMetaItems.SEALED_TUNGSTEN_CELL.getStackForm())
                .duration(160)
                .EUt(VA[GTValues.EV])
                .buildAndRegister();

        // 3. Пустотный магнитный контейнер (64 000 mB)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.plate, VTMaterials.vda, 4)
                .input(OrePrefix.plate, VTMaterials.BoronDopedSiliconCarbide, 2)
                .inputs(VTMetaItems.SEALED_TUNGSTEN_CELL.getStackForm())
                .circuitMeta(1)
                .outputs(VTMetaItems.SEALED_VDA_CAPSULE.getStackForm())
                .duration(240)
                .EUt(VA[GTValues.LuV])
                .buildAndRegister();
        // Сбор фильтра пустотной пыльцы
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, Materials.Trinium, 1)
                .input(foil, Materials.Tritanium, 4)
                .input(OrePrefix.plate, VTMaterials.BoronDopedSiliconCarbide, 2)
                .input(wireFine, Materials.NaquadahAlloy, 8)
                .fluidInputs(Polytetrafluoroethylene.getFluid(288))
                .outputs(VTMetaItems.VOID_POLLEN_FILTER.getStackForm())
                .duration(200)
                .EUt(VA[ZPM])
                .buildAndRegister();

        // Вакуумный корпус спектрометра (2 шт.)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, Materials.Tritanium, 1)
                .input(OrePrefix.plate, GCYMMaterials.HastelloyX, 4)
                .input(OrePrefix.plate, VTMaterials.BoronDopedSiliconCarbide, 2)
                .circuitMeta(6)
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.SPECTROMETER_CASING, 2))
                .duration(100)
                .EUt(VA[ZPM])
                .buildAndRegister();

        // Обмотка магнитного сектора (1 шт.)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.frameGt, Materials.Trinium, 1)
                .input(wireFine, Materials.UraniumRhodiumDinaquadide, 16)
                .input(OrePrefix.plate, VTMaterials.Permendur, 4)
                .fluidInputs(Materials.Helium.getFluid(1000))
                .circuitMeta(6)
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.MAGNETIC_SECTOR_CASING, 1))
                .duration(200)
                .EUt(VA[UV])
                .buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.wireGtDouble, Materials.Graphite, 8)
                .input(foil, VTMaterials.SiliconCarbide, 8)
                .fluidInputs(Materials.Argon.getFluid(1000))
                .outputs(VTMetaBlocks.VT_WIRE_COIL.getItemVariant(VTBlockWireCoil.CoilType.GRAPHITE_COIL, 1))
                .duration(200)
                .EUt(VA[GTValues.HV])
                .buildAndRegister();


        // 1. Базовый квантовый волновод (16 Qubit/t)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 2)
                .input(foil, Polytetrafluoroethylene, 4)
                .input(wireFine, NiobiumTitanium, 4)
                .fluidInputs(PolysiloxaneHybrimer.getFluid(144))
                .outputs(new ItemStack(VTMetaBlocks.QUBIT_PIPE_BASIC, 2))
                .duration(160).EUt(VA[LuV]).buildAndRegister();

        // 2. Продвинутый квантовый волновод (64 Qubit/t)
        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(new ItemStack(VTMetaBlocks.QUBIT_PIPE_BASIC, 2))
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 4)
                .input(foil, Polybenzimidazole, 4)
                .input(wireFine, VanadiumGallium, 4)
                .fluidInputs(PolysiloxaneHybrimer.getFluid(288))
                .outputs(new ItemStack(VTMetaBlocks.QUBIT_PIPE_ADVANCED, 2))
                .duration(200).EUt(VA[ZPM]).buildAndRegister();

        // 3. Сверхпроводящий квантовый волновод (256 Qubit/t)
        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(new ItemStack(VTMetaBlocks.QUBIT_PIPE_ADVANCED, 2))
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 8)
                .input(foil, Polyimide, 4)
                .input(wireFine, YttriumBariumCuprate, 4)
                .fluidInputs(ParyleneC.getFluid(288))
                .outputs(new ItemStack(VTMetaBlocks.QUBIT_PIPE_QUANTUM, 2))
                .duration(240).EUt(VA[UV]).buildAndRegister();

    }
}
