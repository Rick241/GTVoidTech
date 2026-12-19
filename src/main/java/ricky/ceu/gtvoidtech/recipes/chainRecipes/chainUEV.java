package ricky.ceu.gtvoidtech.recipes.chainRecipes;

import static gregicality.multiblocks.api.unification.GCYMMaterials.TitaniumCarbide;
import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.*;
import static gregtech.common.metatileentities.MetaTileEntities.CHEMICAL_REACTOR;
import static ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.withQubits;
import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

import gregtech.api.metatileentity.multiblock.CleanroomType;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.QubitProperty;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockGlassCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

public class chainUEV {

    public static void init() {
        registerBioReactorHardware();
        registerChemPlantPolymersAndChemicals();
        registerBioReactorProcesses();
        registerBiowareSMD();
        registerBiowareCircuits();
    }

    /**
     * 1. Обшивка Bio Reactor, Osmiridium Glass, контроллер и синтез Дубния
     */
    private static void registerBioReactorHardware() {
        // Синтез Дубния в Термоядерном реакторе (Am + Ne -> Db)
        FUSION_RECIPES.recipeBuilder()
                .fluidInputs(Americium.getFluid(144))
                .fluidInputs(Neon.getFluid(1000))
                .fluidOutputs(Dubnium.getFluid(144))
                .duration(128)
                .EUt(VA[ZPM])
                .EUToStart(320_000_000L)
                .buildAndRegister();

        // Osmiridium Reinforced Glass (Fluid Solidifier)
        FLUID_SOLIDFICATION_RECIPES.recipeBuilder()
                .inputs(MetaBlocks.TRANSPARENT_CASING.getItemVariant(BlockGlassCasing.CasingType.LAMINATED_GLASS))
                .fluidInputs(Osmiridium.getFluid(144))
                .outputs(VTMetaBlocks.VT_GLASS_CASING
                        .getItemVariant(VTBlockGlassCasing.CasingType.OSMIRIDIUM_REINFORCED_GLASS))
                .duration(400).EUt(VA[LuV]).buildAndRegister();

        // Bio Reactor Casing
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(plate, Polytetrafluoroethylene, 4)
                .input(screw, Dubnium, 4)
                .input(frameGt, HSSS, 1)
                .circuitMeta(6)
                .fluidInputs(Polytetrafluoroethylene.getFluid(288))
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                        .getItemVariant(VTBlockLargeMultiblockCasing.CasingType.BIO_REACTOR_CASING, 2))
                .duration(150).EUt(VA[ZPM]).buildAndRegister();

        // Контроллер Bio Reactor в Assembly Line
        ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .inputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                        .getItemVariant(VTBlockLargeMultiblockCasing.CasingType.BIO_REACTOR_CASING, 2))
                .input(circuit, MarkerMaterials.Tier.ZPM, 4)
                .input(plate, Darmstadtium, 4)
                .input(stickLong, NaquadahAlloy, 4)
                .input(ELECTRIC_MOTOR_ZPM, 2)
                .input(ELECTRIC_PUMP_ZPM, 2)
                .input(EMITTER_ZPM, 2)
                .input(SENSOR_ZPM, 2)
                .input(wireGtSingle, UraniumRhodiumDinaquadide, 16)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .fluidInputs(Polybenzimidazole.getFluid(576))
                .output(VTMetaTileEntities.BIO_REACTOR)
                .stationResearch(b -> b
                        .researchStack(CHEMICAL_REACTOR[ZPM].getStackForm())
                        .CWUt(32)
                        .EUt(VA[ZPM]))
                .duration(500).EUt(VA[LuV]).buildAndRegister();
    }

    /**
     * 2. Сложный химический синтез в Advanced Chemical Plant + стандартные машины
     */
    private static void registerChemPlantPolymersAndChemicals() {
        // Полиимид (PI) в Advanced Chemical Plant
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(dust, Carbon, 12)
                .circuitMeta(1)
                .fluidInputs(Benzene.getFluid(2000), Nitrogen.getFluid(2000), Oxygen.getFluid(5000))
                .fluidOutputs(Polyimide.getFluid(1152))
                .duration(300).EUt(VA[LuV]).buildAndRegister();

        // Парилен-C в Advanced Chemical Plant
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .circuitMeta(2)
                .fluidInputs(Chlorobenzene.getFluid(2000), Ethylene.getFluid(2000), Chlorine.getFluid(1000))
                .fluidOutputs(ParyleneC.getFluid(1152))
                .duration(260).EUt(VA[LuV]).buildAndRegister();

        // P3HT в Advanced Chemical Plant
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(dust, Sulfur, 1)
                .circuitMeta(3)
                .fluidInputs(Octane.getFluid(1000), Butadiene.getFluid(1000), Chlorobenzene.getFluid(500))
                .output(dust, P3HT, 4)
                .duration(240).EUt(VA[ZPM]).buildAndRegister();

        // PEDOT:PSS в Advanced Chemical Plant
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(dust, Sulfur, 1)
                .circuitMeta(4)
                .fluidInputs(Styrene.getFluid(1000), SulfuricAcid.getFluid(1000), DistilledWater.getFluid(1000))
                .fluidOutputs(PEDOT_PSS.getFluid(1500))
                .duration(240).EUt(VA[ZPM]).buildAndRegister();

        // Полисилоксановый гибример в Advanced Chemical Plant
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(dust, Silicon, 2)
                .circuitMeta(5)
                .fluidInputs(Methane.getFluid(4000), Oxygen.getFluid(2000), Ethanol.getFluid(1000))
                .fluidOutputs(PolysiloxaneHybrimer.getFluid(1000))
                .duration(200).EUt(VA[LuV]).buildAndRegister();

        // PPV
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

        // Масло PAO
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

        // Припой SAC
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

        // Буфер PBS
        MIXER_RECIPES.recipeBuilder()
                .input(dust, Salt, 2)
                .input(dust, RockSalt, 1)
                .fluidInputs(DistilledWater.getFluid(1000))
                .fluidOutputs(PBSBuffer.getFluid(1000))
                .duration(120).EUt(VA[EV]).buildAndRegister();

        // Оптический волновод из SU-8
        CHEMICAL_BATH_RECIPES.recipeBuilder()
                .input(foil, Polyimide, 1)
                .fluidInputs(SU8Photoresist.getFluid(144))
                .output(SU8_COATED_POLYIMIDE, 1)
                .duration(100).EUt(VA[IV]).buildAndRegister();

        // Шаг 2: Лазерная литография волновода через линзу нитрида галлия (Лазерный гравер, без жидкости!)
        LASER_ENGRAVER_RECIPES.recipeBuilder()
                .input(SU8_COATED_POLYIMIDE, 1)
                .notConsumable(lens, GalliumNitride)
                .output(SU8_OPTICAL_WAVEGUIDE, 4)
                .duration(160).EUt(VA[UV]).buildAndRegister();

        // Гибкая полиимидная плата (TSV)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(plate, Polyimide, 2)
                .input(foil, Copper, 4)
                .input(wireFine, Gold, 8)
                .fluidInputs(PolysiloxaneHybrimer.getFluid(144))
                .output(FLEXIBLE_POLYIMIDE_BOARD, 2)
                .duration(200).EUt(VA[UV]).buildAndRegister();
    }

    /**
     * 3. Био-ветка Gregicality в Bio Reactor (без дублирования ванильных предметов GTCEu)
     */
    private static void registerBioReactorProcesses() {
        // 3.1. Питательный агар
        BIO_REACTOR_RECIPES.recipeBuilder()
                .input(dust, Sugar, 4)
                .input(dust, Agar, 2)
                .fluidInputs(PBSBuffer.getFluid(1000))
                .fluidOutputs(NutrientAgar.getFluid(1000))
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(160).EUt(VA[LuV]).buildAndRegister();
        // 3.2. Культивирование бактерии Shewanella
        BIO_REACTOR_RECIPES.recipeBuilder()
                .notConsumable(PETRI_DISH)
                .input(dust, Iron, 1)
                .fluidInputs(NutrientAgar.getFluid(500), Bacteria.getFluid(250))
                .output(dust, ShewanellaBacteria, 4)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(300).EUt(VA[ZPM]).buildAndRegister();
        // 3.3. Размножение культуры Shewanella
        BIO_REACTOR_RECIPES.recipeBuilder()
                .input(dust, ShewanellaBacteria, 1)
                .fluidInputs(SterileGrowthMedium.getFluid(250))
                .output(dust, ShewanellaBacteria, 4)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(200).EUt(VA[UV]).buildAndRegister();
        // 3.4. Обогащённая нейро-среда и Ферментный раствор
        BIO_REACTOR_RECIPES.recipeBuilder()
                .input(dust, ShewanellaBacteria, 2)
                .input(STEM_CELLS, 2)
                .fluidInputs(SterileGrowthMedium.getFluid(1000), PBSBuffer.getFluid(500))
                .fluidOutputs(BiowareGrowthMedium.getFluid(1000), EnzymaticSolution.getFluid(500))
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(300).EUt(VA[UV]).buildAndRegister();
        // 3.5. Нейрональная клеточная культура
        BIO_REACTOR_RECIPES.recipeBuilder()
                .notConsumable(PETRI_DISH)
                .input(STEM_CELLS, 4)
                .fluidInputs(BiowareGrowthMedium.getFluid(500), Oxygen.getFluid(500))
                .fluidOutputs(NeuralStemCulture.getFluid(500))
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(280).EUt(VA[UV]).buildAndRegister();
        // 3.6. Зелёная био-плата из Gregicality (BIOWARE_BOARD — со скриншота 1)
        ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(FLEXIBLE_POLYIMIDE_BOARD, 4)
                .input(NEURO_PROCESSOR, 1)
                .input(STEM_CELLS, 8)
                .input(dust, ShewanellaBacteria, 4)
                .input(foil, Gold, 64)
                .input(wireFine, Platinum, 32)
                .fluidInputs(PolysiloxaneHybrimer.getFluid(576))
                .fluidInputs(NeuralStemCulture.getFluid(1000))
                .output(BIOWARE_BOARD, 8)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(250).EUt(VA[ZPM]).buildAndRegister();
        // 3.7. Травленая био-печатная плата из Gregicality (BIOWARE_PRINTED_BOARD — со скриншота 2)
        ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(BIOWARE_BOARD, 4)
                .input(NEURO_PROCESSOR, 4)
                .input(BIOWARE_SMD_CAPACITOR, 32)
                .input(BIOWARE_SMD_RESISTOR, 16)
                .input(foil, NaquadahAlloy, 32)
                .fluidInputs(SulfuricAcid.getFluid(1000))
                .fluidInputs(BiowareGrowthMedium.getFluid(500))
                .output(BIOWARE_PRINTED_BOARD, 4)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(150).EUt(VA[UV]).buildAndRegister();
        // 3.8. Молекулярный нейроморфный чип (на базе ванильного NEURO_PROCESSOR + P3HT)
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder()
                .input(NEURO_PROCESSOR, 1)
                .input(foil, P3HT, 2)
                .input(wireFine, Gold, 8)
                .fluidInputs(ParyleneC.getFluid(144))
                .output(MOLECULAR_NEUROMORPHIC_CHIP, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(240).EUt(VA[UHV]).buildAndRegister();
        // 3.9. Чип памяти на основе ДНК
        BIO_REACTOR_RECIPES.recipeBuilder()
                .input(SILICON_WAFER, 1)
                .input(foil, Gold, 2)
                .fluidInputs(EnzymaticSolution.getFluid(250), PBSBuffer.getFluid(250))
                .output(DNA_MEMORY_CHIP, 4)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(240).EUt(VA[UV]).buildAndRegister();
        // 3.10. ДНК-оригами каркас с УНТ
        BIO_REACTOR_RECIPES.recipeBuilder()
                .input(DNA_MEMORY_CHIP, 2)
                .input(foil, GrapheneOxide, 4)
                .fluidInputs(EnzymaticSolution.getFluid(250), PBSBuffer.getFluid(500))
                .output(DNA_ORIGAMI_SCAFFOLD, 1)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(300).EUt(VA[UHV]).buildAndRegister();
        // 3.11. Мемристорная кроссбар-матрица Ag/Ag2O
        BIO_REACTOR_RECIPES.recipeBuilder()
                .input(SILICON_WAFER, 1)
                .input(dust, ShewanellaBacteria, 2)
                .input(foil, Silver, 4)
                .fluidInputs(SU8Photoresist.getFluid(300), Oxygen.getFluid(250))
                .output(MEMRISTOR_CROSSBAR_MATRIX, 1)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(400).EUt(VA[UHV]).buildAndRegister();
    }

    /**
     * 4. 5 типов Bioware SMD
     */
    private static void registerBiowareSMD() {
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, P3HT, 1)
                .input(plate, Polyimide, 1)
                .input(wireFine, Gold, 8)
                .fluidInputs(ParyleneC.getFluid(144))
                .output(BIOWARE_SMD_TRANSISTOR, 16)
                .duration(160).EUt(VA[UHV]).buildAndRegister();
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, TantalumNitride, 1)
                .input(plate, Aluminum_oxide, 1)
                .fluidInputs(SU8Photoresist.getFluid(72))
                .output(BIOWARE_SMD_RESISTOR, 32)
                .duration(160).EUt(VA[UHV]).buildAndRegister();
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(dust, BariumTitanate, 1)
                .input(foil, Nickel, 1)
                .fluidInputs(PEDOT_PSS.getFluid(144))
                .output(BIOWARE_SMD_CAPACITOR, 32)
                .duration(160).EUt(VA[UHV]).buildAndRegister();
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(foil, PPV, 1)
                .input(foil, FullereneC60, 1)
                .input(wireFine, ITO, 4)
                .fluidInputs(Chlorobenzene.getFluid(144))
                .output(BIOWARE_SMD_DIODE, 16)
                .duration(160).EUt(VA[UHV]).buildAndRegister();
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(ring, MagnetitePolymer, 1)
                .input(wireFine, Copper, 8)
                .fluidInputs(Epoxy.getFluid(144))
                .output(BIOWARE_SMD_INDUCTOR, 32)
                .duration(160).EUt(VA[UHV]).buildAndRegister();
    }

    /**
     * 5. Вся линейка процессоров Bioware — строго в Circuit Assembler и Стерильной комнате (используя
     * BIOWARE_PRINTED_BOARD!)
     */
    private static void registerBiowareCircuits() {
        // 1. Bioware Processor
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder()
                .input(BIOWARE_PRINTED_BOARD, 1)
                .input(MOLECULAR_NEUROMORPHIC_CHIP, 1)
                .input(DNA_MEMORY_CHIP, 2)
                .input(BIOWARE_SMD_CAPACITOR, 16)
                .input(BIOWARE_SMD_DIODE, 16)
                .input(SU8_OPTICAL_WAVEGUIDE, 4)
                .fluidInputs(SACSolder.getFluid(144))
                .output(BIOWARE_CIRCUIT_PROCESSOR, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(200).EUt(VA[UHV]).buildAndRegister();
        // 2. Bioware Assembly
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder()
                .input(BIOWARE_PRINTED_BOARD, 1)
                .input(BIOWARE_CIRCUIT_PROCESSOR, 2)
                .input(BIOWARE_SMD_INDUCTOR, 16)
                .input(BIOWARE_SMD_CAPACITOR, 20)
                .input(BIOWARE_SMD_RESISTOR, 20)
                .input(RANDOM_ACCESS_MEMORY, 64)
                .fluidInputs(PolysiloxaneHybrimer.getFluid(144))
                .output(BIOWARE_CIRCUIT_NANO_ASSEMBLY, 2)
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(300).EUt(VA[UHV]).buildAndRegister();

        // 3. Bioware Supercomputer (Assembly Line)
        var supercomputerBuilder = ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(BIOWARE_PRINTED_BOARD, 2)
                .input(BIOWARE_CIRCUIT_NANO_ASSEMBLY, 2)
                .input(BIOWARE_SMD_TRANSISTOR, 64)
                .input(BIOWARE_SMD_RESISTOR, 32)
                .input(BIOWARE_SMD_CAPACITOR, 32)
                .input(BIOWARE_SMD_DIODE, 32)
                .input(RANDOM_ACCESS_MEMORY, 32)
                .input(MEMRISTOR_CROSSBAR_MATRIX, 1)
                .input(DNA_ORIGAMI_SCAFFOLD, 1)
                .input(foil, Seaborgium, 16)
                .input(foil, Polybenzimidazole, 16)
                .input(wireGtSingle, RutheniumTriniumAmericiumNeutronate, 8)
                .input(UNSTABLE_STAR, 2)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .fluidInputs(Polybenzimidazole.getFluid(1152))
                .fluidInputs(BiowareGrowthMedium.getFluid(500))
                .output(BIOWARE_CIRCUIT_NANO_COMPUTER, 1)
                .stationResearch(b -> b
                        .researchStack(BIOWARE_CIRCUIT_NANO_ASSEMBLY.getStackForm())
                        .CWUt(128)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UV]);
        supercomputerBuilder.applyProperty(QubitProperty.getInstance(), 64);
        supercomputerBuilder.buildAndRegister();

        // 4. Bioware Mainframe (Assembly Line — 512 Qubit/t)
        withQubits(ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(frameGt, TitaniumCarbide, 2)
                .input(BIOWARE_CIRCUIT_NANO_COMPUTER, 2)
                .input(BIOWARE_SMD_TRANSISTOR, 64)
                .input(BIOWARE_SMD_RESISTOR, 64)
                .input(BIOWARE_SMD_CAPACITOR, 64)
                .input(BIOWARE_SMD_DIODE, 64)
                .input(BIOWARE_SMD_INDUCTOR, 64)
                .input(ADVANCED_SYSTEM_ON_CHIP, 32)
                .input(CU_DIAMOND_HEATSINK, 1)
                .input(wireGtSingle, EnrichedNaquadahTriniumEuropiumDuranide, 8)
                .input(plate, Adamantium, 2)
                .input(foil, Polyimide, 64)
                .input(foil, Polybenzimidazole, 64)
                .input(UNSTABLE_STAR, 6)
                .fluidInputs(SolderingAlloy.getFluid(2880))
                .fluidInputs(Polybenzimidazole.getFluid(2592))
                .fluidInputs(SACSolder.getFluid(1440))
                .fluidInputs(PAOLubricant.getFluid(1000))
                .output(BIOWARE_CIRCUIT_MAINFRAME, 1)
                .stationResearch(b -> b
                        .researchStack(BIOWARE_CIRCUIT_NANO_COMPUTER.getStackForm())
                        .CWUt(256)
                        .EUt(VA[UHV]))
                .duration(800).EUt(VA[UHV]), 512)
                        .buildAndRegister();
    }
}
