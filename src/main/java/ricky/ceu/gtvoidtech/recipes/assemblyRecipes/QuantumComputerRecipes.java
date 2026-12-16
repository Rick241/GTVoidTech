package ricky.ceu.gtvoidtech.recipes.assemblyRecipes;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.*;
import static gregtech.common.metatileentities.MetaTileEntities.*;
import static ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps.QUANTUM_COMPUTER_RECIPES;
import static ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities.*;

import gregtech.api.unification.material.MarkerMaterials;
import gregtech.common.blocks.BlockComputerCasing;
import gregtech.common.blocks.MetaBlocks;

public class QuantumComputerRecipes {

    public static void init() {
        // 1. Контроллер Quantum Computer (Assembly Line — на базе HPCA из GTCEu)
        ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .inputs(HIGH_PERFORMANCE_COMPUTING_ARRAY.getStackForm())
                .inputs(MetaBlocks.COMPUTER_CASING
                        .getItemVariant(BlockComputerCasing.CasingType.ADVANCED_COMPUTER_CASING, 2))
                .input(circuit, MarkerMaterials.Tier.UV, 4)
                .input(circuit, MarkerMaterials.Tier.ZPM, 8)
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 64)
                .input(FIELD_GENERATOR_ZPM, 2)
                .input(SENSOR_ZPM, 4)
                .input(EMITTER_ZPM, 4)
                .input(wireGtSingle, UraniumRhodiumDinaquadide, 32)
                .fluidInputs(SolderingAlloy.getFluid(2304))
                .fluidInputs(Polybenzimidazole.getFluid(1152))
                .fluidInputs(Helium.getFluid(4000))
                .output(QUANTUM_COMPUTER)
                .stationResearch(b -> b
                        .researchStack(HIGH_PERFORMANCE_COMPUTING_ARRAY.getStackForm())
                        .CWUt(64)
                        .EUt(VA[ZPM]))
                .duration(800).EUt(VA[ZPM]).buildAndRegister();

        // 2. Люки кубитов (4 тира: LuV = 16, ZPM = 64, UV = 256, UHV = 1024 Qubit/t)
        // Тир 0: LuV (16 Qubit/t)
        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(OPTICAL_DATA_HATCH_RECEIVER.getStackForm())
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 16)
                .input(circuit, MarkerMaterials.Tier.LuV, 2)
                .input(SENSOR_LuV, 2)
                .input(wireGtSingle, NiobiumTitanium, 8)
                .fluidInputs(SolderingAlloy.getFluid(576))
                .output(QUBIT_INPUT_HATCH[0])
                .duration(300).EUt(VA[LuV]).buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(OPTICAL_DATA_HATCH_TRANSMITTER.getStackForm())
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 16)
                .input(circuit, MarkerMaterials.Tier.LuV, 2)
                .input(EMITTER_LuV, 2)
                .input(wireGtSingle, NiobiumTitanium, 8)
                .fluidInputs(SolderingAlloy.getFluid(576))
                .output(QUBIT_OUTPUT_HATCH[0])
                .duration(300).EUt(VA[LuV]).buildAndRegister();

        // Тир 1: ZPM (64 Qubit/t)
        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(QUBIT_INPUT_HATCH[0].getStackForm())
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 32)
                .input(circuit, MarkerMaterials.Tier.ZPM, 2)
                .input(SENSOR_ZPM, 2)
                .input(wireGtSingle, VanadiumGallium, 8)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .output(QUBIT_INPUT_HATCH[1])
                .duration(300).EUt(VA[ZPM]).buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(QUBIT_OUTPUT_HATCH[0].getStackForm())
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 32)
                .input(circuit, MarkerMaterials.Tier.ZPM, 2)
                .input(EMITTER_ZPM, 2)
                .input(wireGtSingle, VanadiumGallium, 8)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .output(QUBIT_OUTPUT_HATCH[1])
                .duration(300).EUt(VA[ZPM]).buildAndRegister();

        // Тир 2: UV (256 Qubit/t)
        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(QUBIT_INPUT_HATCH[1].getStackForm())
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 64)
                .input(circuit, MarkerMaterials.Tier.UV, 2)
                .input(SENSOR_UV, 2)
                .input(wireGtSingle, YttriumBariumCuprate, 8)
                .fluidInputs(SolderingAlloy.getFluid(2304))
                .output(QUBIT_INPUT_HATCH[2])
                .duration(300).EUt(VA[UV]).buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(QUBIT_OUTPUT_HATCH[1].getStackForm())
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 64)
                .input(circuit, MarkerMaterials.Tier.UV, 2)
                .input(EMITTER_UV, 2)
                .input(wireGtSingle, YttriumBariumCuprate, 8)
                .fluidInputs(SolderingAlloy.getFluid(2304))
                .output(QUBIT_OUTPUT_HATCH[2])
                .duration(300).EUt(VA[UV]).buildAndRegister();

        // Тир 3: UHV (1024 Qubit/t)
        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(QUBIT_INPUT_HATCH[2].getStackForm())
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 64)
                .input(circuit, MarkerMaterials.Tier.UHV, 2)
                .input(SENSOR_UHV, 2)
                .input(wireGtSingle, Europium, 8)
                .fluidInputs(SolderingAlloy.getFluid(4608))
                .output(QUBIT_INPUT_HATCH[3])
                .duration(300).EUt(VA[UHV]).buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .inputs(QUBIT_OUTPUT_HATCH[2].getStackForm())
                .input(QUBIT_CENTRAL_PROCESSING_UNIT, 64)
                .input(circuit, MarkerMaterials.Tier.UHV, 2)
                .input(EMITTER_UHV, 2)
                .input(wireGtSingle, Europium, 8)
                .fluidInputs(SolderingAlloy.getFluid(4608))
                .output(QUBIT_OUTPUT_HATCH[3])
                .duration(300).EUt(VA[UHV]).buildAndRegister();

        // === Рецепты Квантового компьютера (потребление процессоров -> генерация Qubit/t) ===

        // 1. Quantum-линейка (16 -> 32 -> 64 -> 128 Qubit/t)
        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(QUANTUM_PROCESSOR_EV, 1)
                .qubitGen(16)
                .duration(100).EUt(VA[LuV]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(QUANTUM_ASSEMBLY_IV, 1)
                .qubitGen(32)
                .duration(150).EUt(VA[LuV]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(QUANTUM_COMPUTER_LUV, 1)
                .qubitGen(64)
                .duration(200).EUt(VA[ZPM]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(QUANTUM_MAINFRAME_ZPM, 1)
                .qubitGen(128)
                .duration(300).EUt(VA[ZPM]).buildAndRegister();

        // 2. Crystal-линейка (32 -> 64 -> 128 -> 256 Qubit/t)
        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(CRYSTAL_PROCESSOR_IV, 1)
                .qubitGen(32)
                .duration(120).EUt(VA[ZPM]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(CRYSTAL_ASSEMBLY_LUV, 1)
                .qubitGen(64)
                .duration(180).EUt(VA[ZPM]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(CRYSTAL_COMPUTER_ZPM, 1)
                .qubitGen(128)
                .duration(240).EUt(VA[UV]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(CRYSTAL_MAINFRAME_UV, 1)
                .qubitGen(256)
                .duration(360).EUt(VA[UV]).buildAndRegister();

        // 3. Wetware-линейка (64 -> 128 -> 256 -> 512 Qubit/t)
        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(WETWARE_PROCESSOR_LUV, 1)
                .qubitGen(64)
                .duration(160).EUt(VA[UV]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(WETWARE_PROCESSOR_ASSEMBLY_ZPM, 1)
                .qubitGen(128)
                .duration(240).EUt(VA[UV]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(WETWARE_SUPER_COMPUTER_UV, 1)
                .qubitGen(256)
                .duration(320).EUt(VA[UHV]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(WETWARE_MAINFRAME_UHV, 1)
                .qubitGen(512)
                .duration(480).EUt(VA[UHV]).buildAndRegister();

        // 4. Ваша новая Bioware-линейка (128 -> 256 -> 512 -> 1024 Qubit/t)
        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(ricky.ceu.gtvoidtech.common.item.VTMetaItems.BIOWARE_CIRCUIT_PROCESSOR, 1)
                .qubitGen(128)
                .duration(200).EUt(VA[UHV]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(ricky.ceu.gtvoidtech.common.item.VTMetaItems.BIOWARE_CIRCUIT_NANO_ASSEMBLY, 1)
                .qubitGen(256)
                .duration(300).EUt(VA[UHV]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(ricky.ceu.gtvoidtech.common.item.VTMetaItems.BIOWARE_CIRCUIT_NANO_COMPUTER, 1)
                .qubitGen(512)
                .duration(400).EUt(VA[UEV]).buildAndRegister();

        QUANTUM_COMPUTER_RECIPES.recipeBuilder()
                .input(ricky.ceu.gtvoidtech.common.item.VTMetaItems.BIOWARE_CIRCUIT_MAINFRAME, 1)
                .qubitGen(1024)
                .duration(600).EUt(VA[UEV]).buildAndRegister();
    }
}
