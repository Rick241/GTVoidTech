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

        // Регистрация распиловки (Cutting Machine) и прессовки (Forming Press) для всех микросхем
        gregtech.api.items.metaitem. MetaItem<?>.MetaValueItem[] circuitsForImprints = {
                // Ванильные GTCEu (без мейнфреймов)
                ELECTRONIC_CIRCUIT_LV, ELECTRONIC_CIRCUIT_MV,
                INTEGRATED_CIRCUIT_LV, INTEGRATED_CIRCUIT_MV, INTEGRATED_CIRCUIT_HV,
                MICROPROCESSOR_LV, PROCESSOR_MV, PROCESSOR_ASSEMBLY_HV, WORKSTATION_EV,
                NANO_PROCESSOR_HV, NANO_PROCESSOR_ASSEMBLY_EV, NANO_COMPUTER_IV,
                QUANTUM_PROCESSOR_EV, QUANTUM_ASSEMBLY_IV, QUANTUM_COMPUTER_LUV,
                CRYSTAL_PROCESSOR_IV, CRYSTAL_ASSEMBLY_LUV, CRYSTAL_COMPUTER_ZPM,
                WETWARE_PROCESSOR_LUV, WETWARE_PROCESSOR_ASSEMBLY_ZPM, WETWARE_SUPER_COMPUTER_UV,

                // UHV (Quantum Tunnel)
                UHV_CIRCUIT_PROCESSOR, UHV_CIRCUIT_NANO_ASSEMBLY, UHV_CIRCUIT_NANO_COMPUTER,

                // BIOWARE
                BIOWARE_CIRCUIT_PROCESSOR, BIOWARE_CIRCUIT_NANO_ASSEMBLY, BIOWARE_CIRCUIT_NANO_COMPUTER,

                // OPTICAL
                OPTICAL_CIRCUIT_PROCESSOR, OPTICAL_CIRCUIT_NANO_ASSEMBLY, OPTICAL_CIRCUIT_NANO_COMPUTER,

                // EXOTIC
                EXOTIC_CIRCUIT_PROCESSOR, EXOTIC_CIRCUIT_NANO_ASSEMBLY, EXOTIC_CIRCUIT_NANO_COMPUTER,

                // SINGULARITY
                SINGULARITY_CIRCUIT_PROCESSOR, SINGULARITY_CIRCUIT_NANO_ASSEMBLY, SINGULARITY_CIRCUIT_NANO_COMPUTER
        };

        for (gregtech.api.items.metaitem.MetaItem<?>.MetaValueItem circuitItem : circuitsForImprints) {
            registerImprintRecipes(circuitItem.getStackForm());
        }

        // Quantum Processor (16x за цикл — экономия ~30% компонентов)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(EXTREME_CIRCUIT_BOARD, 16)
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 16)
                .input(NANO_CENTRAL_PROCESSING_UNIT, 16)
                .input(ADVANCED_SMD_CAPACITOR, 48)
                .input(ADVANCED_SMD_TRANSISTOR, 48)
                .input(wireFine, Platinum, 64)
                .fluidInputs(SolderingAlloy.getFluid(576))
                .outputs(QUANTUM_PROCESSOR_EV.getStackForm(16))
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(200).EUt(VA[IV]).buildAndRegister();

        // Quantum Assembly (16x за цикл)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(EXTREME_CIRCUIT_BOARD, 8)
                .input(QUANTUM_PROCESSOR_EV, 24)
                .input(ADVANCED_SMD_INDUCTOR, 48)
                .input(ADVANCED_SMD_CAPACITOR, 64)
                .input(RANDOM_ACCESS_MEMORY, 32)
                .input(wireFine, Platinum, 64)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .outputs(QUANTUM_ASSEMBLY_IV.getStackForm(16))
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(300).EUt(VA[IV]).buildAndRegister();

        // Quantum Supercomputer (8x за цикл)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(EXTREME_CIRCUIT_BOARD, 8)
                .input(QUANTUM_ASSEMBLY_IV, 12)
                .input(ADVANCED_SMD_DIODE, 48)
                .input(NOR_MEMORY_CHIP, 32)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .input(wireFine, Platinum, 64)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .outputs(QUANTUM_COMPUTER_LUV.getStackForm(8))
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(400).EUt(VA[LuV]).buildAndRegister();


        // === 2. CRYSTAL ЛИНЕЙКА (IV -> LuV -> ZPM) ===

        // Crystal Processor (16x за цикл)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(ELITE_CIRCUIT_BOARD, 16)
                .input(CRYSTAL_CENTRAL_PROCESSING_UNIT, 16)
                .input(NANO_CENTRAL_PROCESSING_UNIT, 24)
                .input(ADVANCED_SMD_CAPACITOR, 64)
                .input(ADVANCED_SMD_TRANSISTOR, 64)
                .input(wireFine, NiobiumTitanium, 64)
                .fluidInputs(SolderingAlloy.getFluid(720))
                .outputs(CRYSTAL_PROCESSOR_IV.getStackForm(16))
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(250).EUt(VA[LuV]).buildAndRegister();

        // Crystal Assembly (16x за цикл)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(ELITE_CIRCUIT_BOARD, 8)
                .input(CRYSTAL_PROCESSOR_IV, 24)
                .input(ADVANCED_SMD_INDUCTOR, 48)
                .input(ADVANCED_SMD_CAPACITOR, 64)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .input(wireFine, NiobiumTitanium, 64)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .outputs(CRYSTAL_ASSEMBLY_LUV.getStackForm(16))
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(350).EUt(VA[LuV]).buildAndRegister();

        // Crystal Supercomputer (8x за цикл)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(ELITE_CIRCUIT_BOARD, 8)
                .input(CRYSTAL_ASSEMBLY_LUV, 12)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .input(NOR_MEMORY_CHIP, 64)
                .input(NAND_MEMORY_CHIP, 64)
                .input(wireFine, YttriumBariumCuprate, 64)
                .fluidInputs(SolderingAlloy.getFluid(1440))
                .outputs(CRYSTAL_COMPUTER_ZPM.getStackForm(8))
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(450).EUt(VA[ZPM]).buildAndRegister();


        // === 3. WETWARE ЛИНЕЙКА (LuV -> ZPM -> UV) ===

        // Wetware Processor (16x за цикл -> 16 Qubit/t)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(WETWARE_CIRCUIT_BOARD, 16)
                .input(CRYSTAL_CENTRAL_PROCESSING_UNIT, 16)
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 16)
                .input(NANO_CENTRAL_PROCESSING_UNIT, 32)
                .input(ADVANCED_SMD_CAPACITOR, 64)
                .input(wireFine, YttriumBariumCuprate, 64)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .outputs(WETWARE_PROCESSOR_LUV.getStackForm(16))
                .qubits(16)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(400).EUt(VA[UV]).buildAndRegister();

        // Wetware Assembly (16x за цикл -> 32 Qubit/t)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(WETWARE_CIRCUIT_BOARD, 8)
                .input(WETWARE_PROCESSOR_LUV, 24)
                .input(ADVANCED_SMD_INDUCTOR, 48)
                .input(ADVANCED_SMD_CAPACITOR, 64)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .input(wireFine, YttriumBariumCuprate, 64)
                .fluidInputs(SolderingAlloy.getFluid(1440))
                .outputs(WETWARE_PROCESSOR_ASSEMBLY_ZPM.getStackForm(16))
                .qubits(32)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(500).EUt(VA[UV]).buildAndRegister();

        // Wetware Supercomputer (8x за цикл -> 64 Qubit/t)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(WETWARE_CIRCUIT_BOARD, 8)
                .input(WETWARE_PROCESSOR_ASSEMBLY_ZPM, 12)
                .input(ADVANCED_SMD_DIODE, 64)
                .input(NOR_MEMORY_CHIP, 64)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .input(wireFine, Europium, 64)
                .fluidInputs(SolderingAlloy.getFluid(2304))
                .outputs(WETWARE_SUPER_COMPUTER_UV.getStackForm(8))
                .qubits(64)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        // === 4. BIOWARE ЛИНЕЙКА (UHV -> UEV -> UIV) ===

        // Bioware Processor (16x за цикл -> 64 Qubit/t)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(BIOWARE_PRINTED_BOARD, 16)
                .input(MOLECULAR_NEUROMORPHIC_CHIP, 16)
                .input(BIOWARE_SMD_TRANSISTOR, 64)
                .input(BIOWARE_SMD_CAPACITOR, 64)
                .input(BIOWARE_SMD_RESISTOR, 64)
                .input(wireFine, Tritanium, 64)
                .fluidInputs(SolderingAlloy.getFluid(1440))
                .outputs(BIOWARE_CIRCUIT_PROCESSOR.getStackForm(16))
                .qubits(64)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(500).EUt(VA[UHV]).buildAndRegister();

        // Bioware Nano Assembly (8x за цикл -> 128 Qubit/t)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(BIOWARE_PRINTED_BOARD, 8)
                .input(BIOWARE_CIRCUIT_PROCESSOR, 12)
                .input(BIOWARE_SMD_INDUCTOR, 48)
                .input(BIOWARE_SMD_CAPACITOR, 64)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .input(wireFine, Europium, 64)
                .fluidInputs(SolderingAlloy.getFluid(2304))
                .outputs(BIOWARE_CIRCUIT_NANO_ASSEMBLY.getStackForm(8))
                .qubits(128)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        // Bioware Nano Computer (8x за цикл -> 256 Qubit/t)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(BIOWARE_PRINTED_BOARD, 8)
                .input(BIOWARE_CIRCUIT_NANO_ASSEMBLY, 12)
                .input(MEMRISTOR_CROSSBAR_MATRIX, 8)
                .input(DNA_ORIGAMI_SCAFFOLD, 8)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .input(wireGtSingle, RutheniumTriniumAmericiumNeutronate, 32)
                .fluidInputs(Polybenzimidazole.getFluid(2304))
                .outputs(BIOWARE_CIRCUIT_NANO_COMPUTER.getStackForm(8))
                .qubits(256)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(800).EUt(VA[UEV]).buildAndRegister();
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
                .inputs(sliceOut.copy())
                .notConsumable(circuitStack.copy())
                .outputs(imprintOut)
                .duration(200).EUt(VA[IV]).buildAndRegister();
    }
}
