package ricky.ceu.gtvoidtech.common.metatileentities;

import static gregtech.common.metatileentities.MetaTileEntities.registerMetaTileEntity;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.vtid;

import gregtech.api.GTValues;
import gregtech.api.block.machines.MachineItemBlock;

import gregtech.api.metatileentity.SimpleMachineMetaTileEntity;
import gregtech.client.renderer.texture.Textures;
import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEPatternHatch;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.VTAdvancedChemicalReactor;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.VTBedrockCrusher;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.VTHotIsostaticFurnace;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.VTPressureBooster;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.Steam.VTLargeAdvancedBronzeSteamOven;
import ricky.ceu.gtvoidtech.common.metatileentities.multi.multiblockpart.VTBronzeMuffler;

public final class VTMetaTileEntities {

    public static VTBedrockCrusher BEDROCK_CRUSHER;
    public static VTPressureBooster PRESSURE_BOOSTER;
    public static VTHotIsostaticFurnace HOT_ISOSTATIC_FURNACE;
    public static VTAdvancedChemicalReactor ADVANCED_CHEMICAL_REACTOR;
    public static VTLargeAdvancedBronzeSteamOven ADVANCED_STEAM_BRONZE_OVEN;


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

        // Parts first
        BRONZE_MUFFLER = registerMetaTileEntity(3010,
                new VTBronzeMuffler(vtid("bronze_muffler"), VTBronzeMuffler.Variant.BRONZE));
        STEEL_MUFFLER = registerMetaTileEntity(3011,
                new VTBronzeMuffler(vtid("steel_muffler"), VTBronzeMuffler.Variant.STEEL));
        PATTERN_HATCH = registerMetaTileEntity(3012,
                new MTEPatternHatch(vtid("pattern_hatch")));

        // Controllers
        BEDROCK_CRUSHER = registerMetaTileEntity(3000,
                new VTBedrockCrusher(vtid("bedrock_crusher")));
        PRESSURE_BOOSTER = registerMetaTileEntity(3001,
                new VTPressureBooster(vtid("pressure_booster")));
        HOT_ISOSTATIC_FURNACE = registerMetaTileEntity(3002,
                new VTHotIsostaticFurnace(vtid("thermal_isostatic_furnace")));
        ADVANCED_CHEMICAL_REACTOR = registerMetaTileEntity(3003,
                new VTAdvancedChemicalReactor(vtid("advanced_chemical_reactor")));
        ADVANCED_STEAM_BRONZE_OVEN = registerMetaTileEntity(3004,
                new VTLargeAdvancedBronzeSteamOven(vtid("advanced_steam_large_oven")));

    }
}
