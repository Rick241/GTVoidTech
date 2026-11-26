package ricky.ceu.gtvoidtech.common.metatileentities;

import static gregtech.common.metatileentities.MetaTileEntities.registerMetaTileEntity;
import static ricky.ceu.gtvoidtech.api.unification.materials.VTMatBaseElementMaterials.id;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.vtid;

import gregtech.api.GTValues;
import gregtech.api.block.machines.MachineItemBlock;

import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.multiblock.abilities.VTMultiblockAbility;
import ricky.ceu.gtvoidtech.api.util.GTVTLog;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.*;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.Steam.VTLargeAdvancedBronzeSteamOven;
import ricky.ceu.gtvoidtech.common.metatileentities.multi.multiblockpart.VTBronzeMuffler;

public final class VTMetaTileEntities {

    // Controllers
    public static VTBedrockCrusher BEDROCK_CRUSHER;
    public static VTPressureBooster PRESSURE_BOOSTER;
    public static VTHotIsostaticFurnace HOT_ISOSTATIC_FURNACE;
    public static VTAdvancedChemicalReactor ADVANCED_CHEMICAL_REACTOR;

    // Steam
    public static VTLargeAdvancedBronzeSteamOven ADVANCED_STEAM_BRONZE_OVEN;

    // MultiblockParts
    // Правильно (инициализация массива)
    public static final VTBronzeMuffler[] BRONZE_MUFFLER = new VTBronzeMuffler[GTValues.V.length - 1];



    public static void init() {
        MachineItemBlock.addCreativeTab(GTApi.TAB_VT);

        registerMultiblockPart();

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

        //VTMultiblockAbility.registerMultiblockAbility(vt_ability, part);
    }


    public static void registerMultiblockPart() {
        int startId = VTConfigHolder.startIDs.metaItemCustomId + 1;

        for (int i = 0; i < BRONZE_MUFFLER.length; i++) {
            final int id = startId + i;

            BRONZE_MUFFLER[i] = registerMetaTileEntity(id,
                    new VTBronzeMuffler(vtid("bronze_muffler" + i), i));
        }
    }
}

