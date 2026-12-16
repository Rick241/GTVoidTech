package ricky.ceu.gtvoidtech.loaders.recipe;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.*;
import static ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps.*;
import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

import net.minecraft.item.ItemStack;

import gregtech.api.metatileentity.multiblock.CleanroomType;
import gregtech.common.blocks.BlockMultiblockCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;

import ricky.ceu.gtvoidtech.api.util.CircuitImprintHelper;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

public class CircuitAssemblyLineRecipes {

    public static void init() {
        // 1. Крафт контроллера Circuit Assembly Line
        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(MetaTileEntities.ASSEMBLY_LINE.getStackForm())
                .inputs(MetaBlocks.MULTIBLOCK_CASING.getItemVariant(
                        BlockMultiblockCasing.MultiblockCasingType.ASSEMBLY_CONTROL, 4))
                .input(ROBOT_ARM_LuV, 4)
                .input(CONVEYOR_MODULE_LuV, 4)
                .input(circuit, gregtech.api.unification.material.MarkerMaterials.Tier.ZPM, 4)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .outputs(VTMetaTileEntities.CIRCUIT_ASSEMBLY_LINE.getStackForm())
                .duration(600).EUt(VA[LuV]).buildAndRegister();

        // 2. Регистрация отпечатков и массовых рецептов для микросхем

        // Пример: Wetware Processor (16x за один цикл)
        registerImprintRecipes(WETWARE_PROCESSOR_LUV.getStackForm());
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(WETWARE_CIRCUIT_BOARD, 16)
                .input(CRYSTAL_CENTRAL_PROCESSING_UNIT, 16)
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 16)
                .input(NANO_CENTRAL_PROCESSING_UNIT, 32)
                .input(ADVANCED_SMD_CAPACITOR, 64)
                .input(wireFine, YttriumBariumCuprate, 64)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .outputs(WETWARE_PROCESSOR_LUV.getStackForm(16))
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(400).EUt(VA[UV]).buildAndRegister();

        // Bioware Processor (16x за один цикл)
        registerImprintRecipes(BIOWARE_CIRCUIT_PROCESSOR.getStackForm());
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(BIOWARE_PRINTED_BOARD, 16)
                .input(BIOWARE_CIRCUIT_PROCESSOR, 16)
                .input(BIOWARE_SMD_TRANSISTOR, 64)
                .input(BIOWARE_SMD_CAPACITOR, 64)
                .input(BIOWARE_SMD_RESISTOR, 64)
                .input(wireFine, Tritanium, 64)
                .fluidInputs(SolderingAlloy.getFluid(1440))
                .outputs(BIOWARE_CIRCUIT_PROCESSOR.getStackForm(16))
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(500).EUt(VA[UHV]).buildAndRegister();

        // Bioware Nano Assembly (8x за один цикл)
        registerImprintRecipes(BIOWARE_CIRCUIT_NANO_ASSEMBLY.getStackForm());
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(BIOWARE_PRINTED_BOARD, 16)
                .input(BIOWARE_CIRCUIT_PROCESSOR, 16)
                .input(BIOWARE_SMD_INDUCTOR, 64)
                .input(BIOWARE_SMD_CAPACITOR, 64)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .input(wireFine, Europium, 64)
                .fluidInputs(SolderingAlloy.getFluid(2304))
                .outputs(BIOWARE_CIRCUIT_NANO_ASSEMBLY.getStackForm(8))
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(600).EUt(VA[UHV]).buildAndRegister();
    }

    /**
     * Создаёт рецепты распиловки микросхемы на 8 срезов и прессовки в Circuit Imprint.
     */
    public static void registerImprintRecipes(ItemStack circuitStack) {
        ItemStack sliceOut = CircuitImprintHelper.setImprintedCircuit(CIRCUIT_SLICE.getStackForm(8), circuitStack);
        ItemStack imprintOut = CircuitImprintHelper.setImprintedCircuit(CIRCUIT_IMPRINT.getStackForm(1), circuitStack);

        CUTTER_RECIPES.recipeBuilder()
                .inputs(circuitStack.copy())
                .fluidInputs(Lubricant.getFluid(250))
                .outputs(sliceOut)
                .duration(200).EUt(VA[IV]).buildAndRegister();

        FORMING_PRESS_RECIPES.recipeBuilder()
                .input(CIRCUIT_SLICE, 8)
                .notConsumable(circuitStack.copy())
                .outputs(imprintOut)
                .duration(200).EUt(VA[IV]).buildAndRegister();
    }
}
