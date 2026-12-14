package ricky.ceu.gtvoidtech.recipes.chainRecipes;

import static gregicality.multiblocks.api.unification.GCYMMaterials.TitaniumCarbide;
import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;
import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;
import gregtech.api.metatileentity.multiblock.CleanroomType;


public class chainUEV {

    public static void init() {
        registerSupportPolymersAndChemicals();
        registerBioChipsAndMemristors();
        registerBiowareSMD();
        registerBiowareCircuits();
    }

    private static void registerSupportPolymersAndChemicals() {
        // Полиимид (PI)
        CHEMICAL_RECIPES.recipeBuilder()
                .input(dust, Carbon, 12)
                .fluidInputs(Benzene.getFluid(2000))
                .fluidInputs(Nitrogen.getFluid(2000))
                .fluidInputs(Oxygen.getFluid(5000))
                .fluidOutputs(Polyimide.getFluid(1152))
                .duration(300).EUt(VA[IV]).buildAndRegister();

        // Парилен-C
        CHEMICAL_RECIPES.recipeBuilder()
                .fluidInputs(Chlorobenzene.getFluid(2000))
                .fluidInputs(Ethylene.getFluid(2000))
                .fluidOutputs(ParyleneC.getFluid(1152))
                .duration(260).EUt(VA[LuV]).buildAndRegister();

        // P3HT (Поли-3-гексилтиофен)
        CHEMICAL_RECIPES.recipeBuilder()
                .input(dust, Sulfur, 1)
                .fluidInputs(Octane.getFluid(1000))
                .fluidInputs(Butadiene.getFluid(1000))
                .output(dust, P3HT, 4)
                .duration(240).EUt(VA[LuV]).buildAndRegister();

        // PPV (Полифениленвинилен)
        CHEMICAL_RECIPES.recipeBuilder()
                .fluidInputs(Benzene.getFluid(1000))
                .fluidInputs(Ethylene.getFluid(1000))
                .output(dust, PPV, 4)
                .duration(220).EUt(VA[LuV]).buildAndRegister();

        // Фуллерен C60
        BLAST_RECIPES.recipeBuilder()
                .input(dust, Graphene, 60)
                .fluidInputs(Argon.getFluid(1000))
                .output(dust, FullereneC60, 1)
                .blastFurnaceTemp(4200)
                .duration(600).EUt(VA[ZPM]).buildAndRegister();

        // Фоторезист SU-8
        MIXER_RECIPES.recipeBuilder()
                .fluidInputs(Epoxy.getFluid(1000))
                .fluidInputs(Acetone.getFluid(500))
                .fluidOutputs(SU8Photoresist.getFluid(1500))
                .duration(160).EUt(VA[EV]).buildAndRegister();

        // PEDOT:PSS суспензия
        CHEMICAL_RECIPES.recipeBuilder()
                .input(dust, Sulfur, 1)
                .fluidInputs(Styrene.getFluid(1000))
                .fluidInputs(SulfuricAcid.getFluid(1000))
                .fluidOutputs(PEDOT_PSS.getFluid(1000))
                .duration(240).EUt(VA[LuV]).buildAndRegister();

        // Полисилоксановый гибример
        CHEMICAL_RECIPES.recipeBuilder()
                .input(dust, Silicon, 2)
                .fluidInputs(Methane.getFluid(4000))
                .fluidInputs(Oxygen.getFluid(2000))
                .fluidOutputs(PolysiloxaneHybrimer.getFluid(1000))
                .duration(200).EUt(VA[LuV]).buildAndRegister();

        // Полиальфаолефиновое масло (PAO)
        CHEMICAL_RECIPES.recipeBuilder()
                .fluidInputs(Ethylene.getFluid(5000))
                .fluidInputs(Hydrogen.getFluid(2000))
                .fluidOutputs(PAOLubricant.getFluid(2000))
                .duration(200).EUt(VA[IV]).buildAndRegister();

        // Нанокомпозит Fe3O4 / полимер
        MIXER_RECIPES.recipeBuilder()
                .input(dust, Magnetite, 7)
                .fluidInputs(Epoxy.getFluid(288))
                .output(dust, MagnetitePolymer, 8)
                .duration(180).EUt(VA[IV]).buildAndRegister();

        // Нитрид тантала (TaN)
        CHEMICAL_RECIPES.recipeBuilder()
                .input(dust, Tantalum, 1)
                .fluidInputs(Nitrogen.getFluid(1000))
                .output(dust, TantalumNitride, 2)
                .duration(200).EUt(VA[IV]).buildAndRegister();

        // Титанат бария (BaTiO3)
        BLAST_RECIPES.recipeBuilder()
                .input(dust, Barium, 1)
                .input(dust, Rutile, 3)
                .fluidInputs(Oxygen.getFluid(1000))
                .output(dust, BariumTitanate, 5)
                .blastFurnaceTemp(1800)
                .duration(240).EUt(VA[IV]).buildAndRegister();

        // Оксид индия-олова (ITO)
        CHEMICAL_RECIPES.recipeBuilder()
                .input(dust, Indium, 4)
                .input(dust, Tin, 1)
                .fluidInputs(Oxygen.getFluid(7000))
                .output(dust, ITO, 12)
                .duration(180).EUt(VA[IV]).buildAndRegister();

        // Бессвинцовый биосовместимый припой SAC (Sn-Ag-Cu)
        ALLOY_SMELTER_RECIPES.recipeBuilder()
                .input(dust, Tin, 18)
                .input(dust, Silver, 1)
                .output(ingot, SACSolder, 19)
                .duration(200).EUt(VA[HV]).buildAndRegister();

        // Композитный теплоотвод Cu-Diamond
        FORMING_PRESS_RECIPES.recipeBuilder()
                .input(dust, Diamond, 8)
                .input(plate, Copper, 16)
                .output(CU_DIAMOND_HEATSINK, 1)
                .duration(400).EUt(VA[UHV]).buildAndRegister();

        // Фосфатно-солевой буфер (PBS)
        MIXER_RECIPES.recipeBuilder()
                .input(dust, Salt, 2)
                .input(dust, RockSalt, 1)
                .fluidInputs(DistilledWater.getFluid(1000))
                .fluidOutputs(PBSBuffer.getFluid(1000))
                .duration(120).EUt(VA[EV]).buildAndRegister();

        // Оптический волновод из фоторезиста SU-8
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, Polyimide, 1)
                .notConsumable(lens, GalliumNitride)
                .fluidInputs(SU8Photoresist.getFluid(144))
                .output(SU8_OPTICAL_WAVEGUIDE, 4)
                .duration(160).EUt(VA[UV]).buildAndRegister();
    }

    private static void registerBioChipsAndMemristors() {
        // Молекулярный нейроморфный чип
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, Polyimide, 2)
                .input(foil, P3HT, 2)
                .input(wireFine, Gold, 8)
                .fluidInputs(ParyleneC.getFluid(144))
                .output(MOLECULAR_NEUROMORPHIC_CHIP, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(240).EUt(VA[UHV]).buildAndRegister();

        // Чип памяти на основе ДНК
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(ADVANCED_SYSTEM_ON_CHIP, 1)
                .input(foil, Gold, 2)
                .fluidInputs(PBSBuffer.getFluid(250))
                .output(DNA_MEMORY_CHIP, 4)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(200).EUt(VA[UV]).buildAndRegister();

        // Гибкая плата на полиимиде (TSV)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(plate, Polyimide, 2)
                .input(foil, Copper, 4)
                .input(wireFine, Gold, 8)
                .fluidInputs(PolysiloxaneHybrimer.getFluid(144))
                .output(FLEXIBLE_POLYIMIDE_BOARD, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(200).EUt(VA[UV]).buildAndRegister();

        // ДНК-нанотехнологический каркас с углеродными нанотрубками (CNT)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(DNA_MEMORY_CHIP, 2)
                .input(foil, GrapheneOxide, 4)
                .fluidInputs(PBSBuffer.getFluid(500))
                .output(DNA_ORIGAMI_SCAFFOLD, 1)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(300).EUt(VA[UHV]).buildAndRegister();

        // Мемристорная кроссбар-матрица Ag/Ag2O1-x (литография)
        CHEMICAL_BATH_RECIPES.recipeBuilder()
                .input(SILICON_WAFER, 1)
                .fluidInputs(SU8Photoresist.getFluid(300))
                .output(MEMRISTOR_CROSSBAR_MATRIX, 1)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(400).EUt(VA[UHV]).buildAndRegister();

        // Мемристорная матрица (альтернативный «плетёный» путь)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(wireFine, Silver, 32)
                .input(dust, SiliconDioxide, 1)
                .fluidInputs(Oxygen.getFluid(500))
                .output(MEMRISTOR_CROSSBAR_MATRIX, 1)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(600).EUt(VA[UV]).buildAndRegister();
    }

    private static void registerBiowareSMD() {
        // 1. Bio SMD Transistor
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, P3HT, 1)
                .input(plate, Polyimide, 1)
                .input(wireFine, Gold, 8)
                .fluidInputs(ParyleneC.getFluid(144))
                .output(BIOWARE_SMD_TRANSISTOR, 16)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(160).EUt(VA[UHV]).buildAndRegister();

        // 2. Bio SMD Resistor
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, TantalumNitride, 1)
                .input(plate, Aluminum_oxide, 1)
                .fluidInputs(SU8Photoresist.getFluid(72))
                .output(BIOWARE_SMD_RESISTOR, 32)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(160).EUt(VA[UHV]).buildAndRegister();

        // 3. Bio SMD Capacitor
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(dust, BariumTitanate, 1)
                .input(foil, Nickel, 1)
                .fluidInputs(PEDOT_PSS.getFluid(144))
                .output(BIOWARE_SMD_CAPACITOR, 32)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(160).EUt(VA[UHV]).buildAndRegister();

        // 4. Bio SMD Diode
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, PPV, 1)
                .input(foil, FullereneC60, 1)
                .input(wireFine, ITO, 4)
                .fluidInputs(Chlorobenzene.getFluid(144))
                .output(BIOWARE_SMD_DIODE, 16)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(160).EUt(VA[UHV]).buildAndRegister();

        // 5. Bio SMD Inductor
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(ring, MagnetitePolymer, 1)
                .input(wireFine, Copper, 8)
                .fluidInputs(Epoxy.getFluid(144))
                .output(BIOWARE_SMD_INDUCTOR, 32)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(160).EUt(VA[UHV]).buildAndRegister();
    }

    /**
     * 4. Вся линейка процессоров Bioware — строго в Circuit Assembler и в Стерильной комнате (STERILE_CLEANROOM)
     */
    private static void registerBiowareCircuits() {
        // 1. Bioware Processor (5 предметов + 1 жидкость)
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder()
                .input(MOLECULAR_NEUROMORPHIC_CHIP, 1)
                .input(DNA_MEMORY_CHIP, 2)
                .input(BIOWARE_SMD_CAPACITOR, 16)
                .input(BIOWARE_SMD_DIODE, 16)
                .input(SU8_OPTICAL_WAVEGUIDE, 4)
                .fluidInputs(SACSolder.getFluid(144))
                .output(BIOWARE_CIRCUIT_PROCESSOR, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(200).EUt(VA[UHV]).buildAndRegister();

        // 2. Bioware Assembly (6 предметов + 1 жидкость)
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder()
                .input(BIOWARE_CIRCUIT_PROCESSOR, 2)
                .input(FLEXIBLE_POLYIMIDE_BOARD, 1)
                .input(BIOWARE_SMD_INDUCTOR, 16)
                .input(BIOWARE_SMD_CAPACITOR, 20)
                .input(BIOWARE_SMD_RESISTOR, 20)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .fluidInputs(PolysiloxaneHybrimer.getFluid(144))
                .output(BIOWARE_CIRCUIT_NANO_ASSEMBLY, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(300).EUt(VA[UHV]).buildAndRegister();

        // 3. Bioware Supercomputer (6 предметов + 1 жидкость)
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder()
                .input(BIOWARE_CIRCUIT_NANO_ASSEMBLY, 2)
                .input(MEMRISTOR_CROSSBAR_MATRIX, 1)
                .input(DNA_ORIGAMI_SCAFFOLD, 1)
                .input(ADVANCED_SYSTEM_ON_CHIP, 2)
                .input(BIOWARE_SMD_CAPACITOR, 16)
                .input(BIOWARE_SMD_DIODE, 16)
                .fluidInputs(SACSolder.getFluid(288))
                .output(BIOWARE_CIRCUIT_NANO_COMPUTER, 1)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(600).EUt(VA[UEV]).buildAndRegister();

        // 4. Bioware Mainframe (6 предметов + 1 жидкость)
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder()
                .input(BIOWARE_CIRCUIT_NANO_COMPUTER, 2)
                .input(frameGt, TitaniumCarbide, 4)
                .input(CU_DIAMOND_HEATSINK, 1)
                .input(BIOWARE_SMD_TRANSISTOR, 32)
                .input(BIOWARE_SMD_DIODE, 32)
                .input(wireGtSingle, EnrichedNaquadahTriniumEuropiumDuranide, 64)
                .fluidInputs(SACSolder.getFluid(1440))
                .output(BIOWARE_CIRCUIT_MAINFRAME, 1)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(1200).EUt(VA[UEV]).buildAndRegister();
    }
}