package ricky.ceu.gtvoidtech.recipes.chainRecipes;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.*;
import static ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.withQubits;
import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

import gregtech.api.metatileentity.multiblock.CleanroomType;

public class chainUIV {

    public static void init() {
        registerOpticalMaterials();
        registerOpticalIntermediates();
        registerOpticalSMD();
        registerOpticalCircuits();
    }

    /**
     * 1. Синтез оптических материалов, стёкол ZBLAN и фотополимеров
     */
    private static void registerOpticalMaterials() {
        // Ниобат лития (LiNbO3)
        BLAST_RECIPES.recipeBuilder()
                .input(dust, Lithium, 1)
                .input(dust, Niobium, 1)
                .fluidInputs(Oxygen.getFluid(3000))
                .output(dust, LithiumNiobate, 5)
                .blastFurnaceTemp(3600)
                .duration(240).EUt(VA[ZPM]).buildAndRegister();

        // Арсенид индия-галлия (InGaAs)
        MIXER_RECIPES.recipeBuilder()
                .input(dust, Indium, 1)
                .input(dust, Gallium, 1)
                .input(dust, Arsenic, 2)
                .output(dust, IndiumGalliumArsenide, 4)
                .duration(200).EUt(VA[ZPM]).buildAndRegister();

        // Фторидное стекло ZBLAN
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(dust, Zirconium, 5)
                .input(dust, Barium, 2)
                .input(dust, Lanthanum, 1)
                .input(dust, Aluminium, 1)
                .input(dust, Sodium, 2)
                .circuitMeta(6)
                .fluidInputs(Fluorine.getFluid(30000))
                .output(dust, ZBLAN, 41)
                .duration(400).EUt(VA[UV]).buildAndRegister();

        // Легированный эрбием ZBLAN
        MIXER_RECIPES.recipeBuilder()
                .input(dust, ZBLAN, 10)
                .input(dust, Erbium, 1)
                .output(dust, ErbiumDopedZBLAN, 11)
                .duration(240).EUt(VA[UV]).buildAndRegister();

        // Полиметилметакрилат (PMMA)
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .circuitMeta(7)
                .fluidInputs(Acetone.getFluid(1000), Methanol.getFluid(1000), CarbonMonoxide.getFluid(1000))
                .fluidOutputs(PMMA.getFluid(1152))
                .duration(280).EUt(VA[ZPM]).buildAndRegister();

        // Бета-борат бария (BBO)
        BLAST_RECIPES.recipeBuilder()
                .input(dust, Barium, 1)
                .input(dust, Boron, 2)
                .fluidInputs(Oxygen.getFluid(4000))
                .output(dust, BariumBorate, 7)
                .blastFurnaceTemp(3200)
                .duration(220).EUt(VA[ZPM]).buildAndRegister();

        // Иммерсионный оптический хладагент
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(dust, Carbon, 4)
                .circuitMeta(8)
                .fluidInputs(Fluorine.getFluid(8000), DistilledWater.getFluid(1000))
                .fluidOutputs(OpticalCoolant.getFluid(2000))
                .duration(260).EUt(VA[UV]).buildAndRegister();

        // УФ-отверждаемый фотополимер
        MIXER_RECIPES.recipeBuilder()
                .fluidInputs(PMMA.getFluid(576))
                .fluidInputs(SU8Photoresist.getFluid(576))
                .fluidOutputs(LiquidPhotopolymer.getFluid(1152))
                .duration(180).EUt(VA[UV]).buildAndRegister();
    }

    /**
     * 2. Промежуточные компоненты ветки Optical (с использованием кубитов)
     */
    private static void registerOpticalIntermediates() {
        // Необработанная оптическая плата
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(plate, ZBLAN, 2)
                .input(plate, LithiumNiobate, 1)
                .input(foil, PMMA, 4)
                .fluidInputs(LiquidPhotopolymer.getFluid(288))
                .output(OPTICAL_BOARD, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(240).EUt(VA[UHV]).buildAndRegister();

        // Травленая оптическая печатная плата
        CHEMICAL_BATH_RECIPES.recipeBuilder()
                .input(OPTICAL_BOARD, 1)
                .fluidInputs(Silver.getFluid(288))
                .output(OPTICAL_PRINTED_BOARD, 1)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(200).EUt(VA[UHV]).buildAndRegister();

        // Фотонно-кристаллическая пластина (Assembly Line — 128 Qubit/t)
        withQubits(ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(GALLIUM_NITRIDE_WAFER, 1)
                .input(plate, LithiumNiobate, 2)
                .input(lens, BariumBorate, 1)
                .input(foil, ErbiumDopedZBLAN, 4)
                .fluidInputs(LiquidPhotopolymer.getFluid(576))
                .fluidInputs(OpticalCoolant.getFluid(500))
                .output(PHOTONIC_CRYSTAL_WAFER, 2)
                .stationResearch(b -> b
                        .researchStack(GALLIUM_NITRIDE_WAFER.getStackForm())
                        .CWUt(128)
                        .EUt(VA[UHV]))
                .duration(400).EUt(VA[UEV]), 128)
                        .buildAndRegister();

        // Оптический центральный процессор (Optical CPU)
        LASER_ENGRAVER_RECIPES.recipeBuilder()
                .input(PHOTONIC_CRYSTAL_WAFER, 1)
                .notConsumable(lens, LithiumNiobate)
                .output(OPTICAL_CENTRAL_PROCESSING_UNIT, 4)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(300).EUt(VA[UEV]).buildAndRegister();

        // Матрица микролазеров
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(plate, IndiumGalliumArsenide, 2)
                .input(lens, BariumBorate, 4)
                .input(foil, Baryonic_Bedrock_Alloy, 2)
                .input(wireFine, ErbiumDopedZBLAN, 8)
                .fluidInputs(OpticalCoolant.getFluid(288))
                .output(LASER_DIODE_ARRAY, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(260).EUt(VA[UEV]).buildAndRegister();

        // Оптический волноводный разветвитель
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(plate, ErbiumDopedZBLAN, 2)
                .input(SU8_OPTICAL_WAVEGUIDE, 4)
                .input(ring, Baryonic_Bedrock_Alloy, 2)
                .fluidInputs(LiquidPhotopolymer.getFluid(144))
                .output(OPTICAL_WAVEGUIDE_COUPLER, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(240).EUt(VA[UEV]).buildAndRegister();
    }

    /**
     * 3. 5 типов Optical SMD на базе Baryonic_Bedrock_Alloy
     */
    private static void registerOpticalSMD() {
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, Baryonic_Bedrock_Alloy, 1)
                .input(foil, IndiumGalliumArsenide, 1)
                .input(wireFine, ErbiumDopedZBLAN, 8)
                .fluidInputs(LiquidPhotopolymer.getFluid(144))
                .output(OPTICAL_SMD_TRANSISTOR, 16)
                .duration(180).EUt(VA[UEV]).buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .input(dust, Baryonic_Bedrock_Alloy, 1)
                .input(plate, LithiumNiobate, 1)
                .input(wireFine, Baryonic_Bedrock_Alloy, 4)
                .fluidInputs(PMMA.getFluid(144))
                .output(OPTICAL_SMD_RESISTOR, 32)
                .duration(180).EUt(VA[UEV]).buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, Baryonic_Bedrock_Alloy, 2)
                .input(plate, BariumBorate, 1)
                .fluidInputs(OpticalCoolant.getFluid(144))
                .output(OPTICAL_SMD_CAPACITOR, 32)
                .duration(180).EUt(VA[UEV]).buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, IndiumGalliumArsenide, 1)
                .input(lens, BariumBorate, 1)
                .input(wireFine, Baryonic_Bedrock_Alloy, 8)
                .fluidInputs(LiquidPhotopolymer.getFluid(144))
                .output(OPTICAL_SMD_DIODE, 16)
                .duration(180).EUt(VA[UEV]).buildAndRegister();

        ASSEMBLER_RECIPES.recipeBuilder()
                .input(ring, Baryonic_Bedrock_Alloy, 1)
                .input(wireFine, ErbiumDopedZBLAN, 8)
                .fluidInputs(PMMA.getFluid(144))
                .output(OPTICAL_SMD_INDUCTOR, 32)
                .duration(180).EUt(VA[UEV]).buildAndRegister();
    }

    /**
     * 4. Сборка 4 ступеней Optical микросхем (Одиночная + Массовая в CAL с кубитами)
     */
    private static void registerOpticalCircuits() {
        // --- 4.1. Optical Processor (UHV) ---
        // Одиночная сборка (для создания первого отпечатка)
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder()
                .input(OPTICAL_PRINTED_BOARD, 1)
                .input(OPTICAL_CENTRAL_PROCESSING_UNIT, 1)
                .input(LASER_DIODE_ARRAY, 2)
                .input(OPTICAL_SMD_CAPACITOR, 16)
                .input(OPTICAL_SMD_TRANSISTOR, 16)
                .input(OPTICAL_WAVEGUIDE_COUPLER, 2)
                .fluidInputs(SACSolder.getFluid(288))
                .output(OPTICAL_CIRCUIT_PROCESSOR, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(240).EUt(VA[UEV]).buildAndRegister();

        // Массовая сборка в CAL (16x -> 256 Qubit/t)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(OPTICAL_PRINTED_BOARD, 16)
                .input(OPTICAL_CENTRAL_PROCESSING_UNIT, 16)
                .input(LASER_DIODE_ARRAY, 24)
                .input(OPTICAL_SMD_CAPACITOR, 64)
                .input(OPTICAL_SMD_TRANSISTOR, 64)
                .input(OPTICAL_WAVEGUIDE_COUPLER, 24)
                .fluidInputs(SACSolder.getFluid(2304))
                .outputs(OPTICAL_CIRCUIT_PROCESSOR.getStackForm(16))
                .qubits(256)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(600).EUt(VA[UEV]).buildAndRegister();

        // --- 4.2. Optical Nano Assembly (UEV) ---
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder()
                .input(OPTICAL_PRINTED_BOARD, 1)
                .input(OPTICAL_CIRCUIT_PROCESSOR, 2)
                .input(OPTICAL_SMD_INDUCTOR, 16)
                .input(OPTICAL_SMD_CAPACITOR, 24)
                .input(OPTICAL_SMD_RESISTOR, 24)
                .input(wireFine, Baryonic_Bedrock_Alloy, 16)
                .fluidInputs(OpticalCoolant.getFluid(288))
                .output(OPTICAL_CIRCUIT_NANO_ASSEMBLY, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(360).EUt(VA[UEV]).buildAndRegister();

        // Массовая сборка в CAL (8x -> 512 Qubit/t)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(OPTICAL_PRINTED_BOARD, 8)
                .input(OPTICAL_CIRCUIT_PROCESSOR, 12)
                .input(OPTICAL_SMD_INDUCTOR, 48)
                .input(OPTICAL_SMD_CAPACITOR, 64)
                .input(OPTICAL_SMD_RESISTOR, 64)
                .input(wireFine, Baryonic_Bedrock_Alloy, 64)
                .fluidInputs(OpticalCoolant.getFluid(1152))
                .outputs(OPTICAL_CIRCUIT_NANO_ASSEMBLY.getStackForm(8))
                .qubits(512)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(700).EUt(VA[UIV]).buildAndRegister();

        // --- 4.3. Optical Nano Computer (UIV) ---
        withQubits(ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(OPTICAL_PRINTED_BOARD, 2)
                .input(OPTICAL_CIRCUIT_NANO_ASSEMBLY, 2)
                .input(OPTICAL_SMD_TRANSISTOR, 64)
                .input(OPTICAL_SMD_RESISTOR, 48)
                .input(OPTICAL_SMD_CAPACITOR, 48)
                .input(OPTICAL_SMD_DIODE, 48)
                .input(LASER_DIODE_ARRAY, 4)
                .input(OPTICAL_WAVEGUIDE_COUPLER, 4)
                .input(foil, Baryonic_Bedrock_Alloy, 32)
                .input(wireGtSingle, Baryonic_Bedrock_Alloy, 8)
                .fluidInputs(SolderingAlloy.getFluid(2304))
                .fluidInputs(OpticalCoolant.getFluid(1000))
                .output(OPTICAL_CIRCUIT_NANO_COMPUTER, 1)
                .stationResearch(b -> b
                        .researchStack(OPTICAL_CIRCUIT_NANO_ASSEMBLY.getStackForm())
                        .CWUt(256)
                        .EUt(VA[UEV]))
                .duration(800).EUt(VA[UIV]), 512)
                        .buildAndRegister();

        // Массовая сборка в CAL (8x -> 1024 Qubit/t)
        CIRCUIT_ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(OPTICAL_PRINTED_BOARD, 8)
                .input(OPTICAL_CIRCUIT_NANO_ASSEMBLY, 12)
                .input(OPTICAL_SMD_DIODE, 64)
                .input(LASER_DIODE_ARRAY, 16)
                .input(OPTICAL_WAVEGUIDE_COUPLER, 16)
                .input(wireFine, Baryonic_Bedrock_Alloy, 64)
                .fluidInputs(OpticalCoolant.getFluid(2304))
                .outputs(OPTICAL_CIRCUIT_NANO_COMPUTER.getStackForm(8))
                .qubits(1024)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(900).EUt(VA[UIV]).buildAndRegister();

        // --- 4.4. Optical Mainframe (UXV — только в Assembly Line, 2048 Qubit/t) ---
        withQubits(ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(frameGt, Baryonic_Bedrock_Alloy, 4)
                .input(OPTICAL_CIRCUIT_NANO_COMPUTER, 2)
                .input(OPTICAL_SMD_TRANSISTOR, 64)
                .input(OPTICAL_SMD_RESISTOR, 64)
                .input(OPTICAL_SMD_CAPACITOR, 64)
                .input(OPTICAL_SMD_DIODE, 64)
                .input(OPTICAL_SMD_INDUCTOR, 64)
                .input(LASER_DIODE_ARRAY, 8)
                .input(OPTICAL_WAVEGUIDE_COUPLER, 8)
                .input(CU_DIAMOND_HEATSINK, 2)
                .input(plate, Baryonic_Bedrock_Alloy, 8)
                .input(foil, ErbiumDopedZBLAN, 64)
                .input(UNSTABLE_STAR, 8)
                .fluidInputs(SolderingAlloy.getFluid(4608))
                .fluidInputs(OpticalCoolant.getFluid(2000))
                .fluidInputs(SACSolder.getFluid(2880))
                .output(OPTICAL_CIRCUIT_MAINFRAME, 1)
                .stationResearch(b -> b
                        .researchStack(OPTICAL_CIRCUIT_NANO_COMPUTER.getStackForm())
                        .CWUt(512)
                        .EUt(VA[UIV]))
                .duration(1000).EUt(VA[UIV]), 2048)
                        .buildAndRegister();
    }
}
