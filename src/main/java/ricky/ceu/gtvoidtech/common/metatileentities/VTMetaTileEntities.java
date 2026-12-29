package ricky.ceu.gtvoidtech.common.metatileentities;

import static gregtech.common.metatileentities.MetaTileEntities.registerMetaTileEntity;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.vtid;

import gregtech.api.GTValues;
import gregtech.api.block.machines.MachineItemBlock;
import gregtech.api.metatileentity.SimpleMachineMetaTileEntity;
import gregtech.api.util.GTUtility;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityEnergyHatch;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityFluidHatch;
import gregtech.common.metatileentities.multi.multiblockpart.MetaTileEntityRotorHolder;

import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEAntimatterHatch;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEPatternHatch;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidFilterBlock;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidRiftScanner;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.*;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.Steam.VTLargeAdvancedBronzeSteamOven;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.advChemReactorPlant.VTAdvancedChemicalReactor;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.annihilation.VTAnnihilationReactor;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.bedrockcrusher.VTBedrockCrusher;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.bioReactor.VTBioReactor;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.cirAssemLine.VTCircuitAssemblyLine;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.collapsReactor.MetaTileEntityCollapsarReactor;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.hif.VTHotIsostaticFurnace;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.massSpectrometr.VTMassSpectrometer;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.quantComp.VTQuantumComputer;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.voidCollector.VTVoidDustCollector;
import ricky.ceu.gtvoidtech.common.metatileentities.multi.multiblockpart.VTBronzeMuffler;
import ricky.ceu.gtvoidtech.common.metatileentities.multi.multiblockpart.VTFilterHatch;
import ricky.ceu.gtvoidtech.common.metatileentities.multiblockpart.MetaTileEntityQubitHatch;

public final class VTMetaTileEntities {

    private VTMetaTileEntities() {}

    public static int id = VTConfigHolder.startIDs.metaMachineId;

    public static VTBedrockCrusher BEDROCK_CRUSHER;
    public static VTPressureBooster PRESSURE_BOOSTER;
    public static VTHotIsostaticFurnace HOT_ISOSTATIC_FURNACE;
    public static VTAdvancedChemicalReactor ADVANCED_CHEMICAL_REACTOR;
    public static VTLargeAdvancedBronzeSteamOven ADVANCED_STEAM_BRONZE_OVEN;
    public static VTFilterHatch FILTER_HATCH;
    public static VTVoidDustCollector VOID_DUST_COLLECTOR;
    public static MTEVoidFilterBlock VOID_FILTER_BLOCK;
    public static MTEVoidRiftScanner VOID_RIFT_SCANNER;
    public static VTMassSpectrometer MASS_SPECTROMETER;
    public static VTNeutronCollector NEUTRON_COLLECTOR;
    public static MetaTileEntityEnergyHatch ENERGY_INPUT_HATCH_UIV;
    public static MetaTileEntityEnergyHatch ENERGY_OUTPUT_HATCH_UIV;
    public static MetaTileEntityFluidHatch FLUID_IMPORT_HATCH_UIV;
    public static MetaTileEntityFluidHatch FLUID_EXPORT_HATCH_UIV;
    public static MetaTileEntityEnergyHatch ENERGY_INPUT_HATCH_4A_UIV;
    public static MetaTileEntityEnergyHatch ENERGY_OUTPUT_HATCH_4A_UIV;
    public static MetaTileEntityEnergyHatch ENERGY_INPUT_HATCH_16A_UIV;
    public static MetaTileEntityEnergyHatch ENERGY_OUTPUT_HATCH_16A_UIV;
    public static VTBioReactor BIO_REACTOR;
    public static MetaTileEntityQubitHatch[] QUBIT_INPUT_HATCH;
    public static MetaTileEntityQubitHatch[] QUBIT_OUTPUT_HATCH;
    public static VTQuantumComputer QUANTUM_COMPUTER;
    public static VTCircuitAssemblyLine CIRCUIT_ASSEMBLY_LINE;
    public static VTAnnihilationReactor ANNIHILATION_REACTOR;

    public static MetaTileEntityRotorHolder[] VT_ROTOR_HOLDERS = new MetaTileEntityRotorHolder[4];

    public static MetaTileEntityCollapsarReactor COLLAPSAR_REACTOR;

    public static MTEAntimatterHatch ANTIMATTER_HATCH;

    // public static VTHyperPlasmaTurbine HYPER_PLASMA_TURBINE;

    public static final SimpleMachineMetaTileEntity[] DISASSEMBLER = new SimpleMachineMetaTileEntity[GTValues.V.length -
            1];

    /**
     * Бронзовый steam muffler (один, не массив тиров)
     */
    public static VTBronzeMuffler BRONZE_MUFFLER;
    /**
     * Стальной steam muffler
     */
    public static VTBronzeMuffler STEEL_MUFFLER;

    public static MTEPatternHatch PATTERN_HATCH;

    public static void init() {
        MachineItemBlock.addCreativeTab(GTApi.TAB_VT);

        ANTIMATTER_HATCH = registerMetaTileEntity(id++, new MTEAntimatterHatch(vtid("antimatter_hatch")));

        // Rotor Holders
        int[] rotorTiers = { GTValues.UHV, GTValues.UEV, GTValues.UIV, GTValues.UXV };
        for (int i = 0; i < rotorTiers.length; i++) {
            int tier = rotorTiers[i];
            String tierName = GTValues.VN[tier].toLowerCase();
            VT_ROTOR_HOLDERS[i] = registerMetaTileEntity(id++,
                    new MetaTileEntityRotorHolder(vtid("rotor_holder." + tierName), tier));
        }

        // Parts first
        BRONZE_MUFFLER = registerMetaTileEntity(id++,
                new VTBronzeMuffler(vtid("bronze_muffler"), VTBronzeMuffler.Variant.BRONZE));
        STEEL_MUFFLER = registerMetaTileEntity(id++,
                new VTBronzeMuffler(vtid("steel_muffler"), VTBronzeMuffler.Variant.STEEL));
        PATTERN_HATCH = registerMetaTileEntity(id++,
                new MTEPatternHatch(vtid("pattern_hatch")));

        // Controllers
        BEDROCK_CRUSHER = registerMetaTileEntity(id++,
                new VTBedrockCrusher(vtid("bedrock_crusher")));
        PRESSURE_BOOSTER = registerMetaTileEntity(id++,
                new VTPressureBooster(vtid("pressure_booster")));
        HOT_ISOSTATIC_FURNACE = registerMetaTileEntity(id++,
                new VTHotIsostaticFurnace(vtid("thermal_isostatic_furnace")));
        ADVANCED_CHEMICAL_REACTOR = registerMetaTileEntity(id++,
                new VTAdvancedChemicalReactor(vtid("advanced_chemical_reactor")));
        ADVANCED_STEAM_BRONZE_OVEN = registerMetaTileEntity(id++,
                new VTLargeAdvancedBronzeSteamOven(vtid("advanced_steam_large_oven")));

        NEUTRON_COLLECTOR = registerMetaTileEntity(id++,
                new VTNeutronCollector(vtid("neutronium_collector")));

        FILTER_HATCH = registerMetaTileEntity(id++, new VTFilterHatch(vtid("filter_hatch"), GTValues.LuV));

        VOID_DUST_COLLECTOR = registerMetaTileEntity(id++,
                new VTVoidDustCollector(vtid("void_dust_collector")));
        VOID_FILTER_BLOCK = registerMetaTileEntity(id++,
                new MTEVoidFilterBlock(vtid("void_filter_block")));

        VOID_RIFT_SCANNER = registerMetaTileEntity(id++,
                new MTEVoidRiftScanner(vtid("void_rift_scanner")));

        BIO_REACTOR = registerMetaTileEntity(id++,
                new VTBioReactor(vtid("bio_reactor")));

        // HYPER_PLASMA_TURBINE = registerMetaTileEntity(id++, new VTHyperPlasmaTurbine(vtid("hyper_plasma_turbine")));

        ANNIHILATION_REACTOR = registerMetaTileEntity(id++, new VTAnnihilationReactor(vtid("annihilation_reactor")));

        for (int i = GTValues.LV; i <= GTValues.UV; i++) {
            String tierName = GTValues.VN[i].toLowerCase();
            DISASSEMBLER[i] = registerMetaTileEntity(id++,
                    new SimpleMachineMetaTileEntity(
                            vtid("disassembler." + tierName),
                            VTRecipeMaps.DISASSEMBLER_RECIPES,
                            Textures.ASSEMBLER_OVERLAY,
                            i,
                            true,
                            GTUtility.defaultTankSizeFunction));
        }

        CIRCUIT_ASSEMBLY_LINE = registerMetaTileEntity(id++,
                new VTCircuitAssemblyLine(vtid("circuit_assembly_line")));

        MASS_SPECTROMETER = registerMetaTileEntity(id++,
                new VTMassSpectrometer(vtid("mass_spectrometer")));

        COLLAPSAR_REACTOR = registerMetaTileEntity(id++,
                new MetaTileEntityCollapsarReactor(vtid("collapsar_reactor")));

        // ===========================UIV Энергетические разъёмы===========================
        ENERGY_INPUT_HATCH_UIV = registerMetaTileEntity(id++,
                new MetaTileEntityEnergyHatch(vtid("energy_hatch.input.uiv"), GTValues.UIV, 2, false));

        ENERGY_OUTPUT_HATCH_UIV = registerMetaTileEntity(id++,
                new MetaTileEntityEnergyHatch(vtid("energy_hatch.output.uiv"), GTValues.UIV, 2, true));

        ENERGY_INPUT_HATCH_4A_UIV = registerMetaTileEntity(id++,
                new MetaTileEntityEnergyHatch(vtid("energy_hatch.input_4a.uiv"), GTValues.UIV, 4, false));

        ENERGY_OUTPUT_HATCH_4A_UIV = registerMetaTileEntity(id++,
                new MetaTileEntityEnergyHatch(vtid("energy_hatch.output_4a.uiv"), GTValues.UIV, 4, true));

        ENERGY_INPUT_HATCH_16A_UIV = registerMetaTileEntity(id++,
                new MetaTileEntityEnergyHatch(vtid("energy_hatch.input_16a.uiv"), GTValues.UIV, 16, false));

        ENERGY_OUTPUT_HATCH_16A_UIV = registerMetaTileEntity(id++,
                new MetaTileEntityEnergyHatch(vtid("energy_hatch.output_16a.uiv"), GTValues.UIV, 16, true));

        // ===========================UIV Жидкостные люки===========================
        FLUID_IMPORT_HATCH_UIV = registerMetaTileEntity(id++,
                new MetaTileEntityFluidHatch(vtid("fluid_hatch.import.uiv"), GTValues.UIV, false));

        FLUID_EXPORT_HATCH_UIV = registerMetaTileEntity(id++,
                new MetaTileEntityFluidHatch(vtid("fluid_hatch.export.uiv"), GTValues.UIV, true));

        // Регистрация Кубитовых люков
        QUBIT_INPUT_HATCH = new MetaTileEntityQubitHatch[4];
        QUBIT_OUTPUT_HATCH = new MetaTileEntityQubitHatch[4];

        int[] qubitTiers = { GTValues.LuV, GTValues.ZPM, GTValues.UV, GTValues.UHV };
        int[] qubitAmperes = { 16, 64, 256, 1024 };
        for (int i = 0; i < qubitTiers.length; i++) {
            int tier = qubitTiers[i];
            int amp = qubitAmperes[i];
            String tierName = GTValues.VN[tier].toLowerCase();

            QUBIT_INPUT_HATCH[i] = registerMetaTileEntity(id++,
                    new MetaTileEntityQubitHatch(vtid("qubit_input_hatch." + tierName), tier, amp, false));
            QUBIT_OUTPUT_HATCH[i] = registerMetaTileEntity(id++,
                    new MetaTileEntityQubitHatch(vtid("qubit_output_hatch." + tierName), tier, amp, true));
        }

        QUANTUM_COMPUTER = registerMetaTileEntity(id++,
                new VTQuantumComputer(vtid("quantum_computer")));
    }
}
