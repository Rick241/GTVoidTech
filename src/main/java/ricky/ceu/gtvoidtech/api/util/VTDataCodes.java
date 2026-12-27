package ricky.ceu.gtvoidtech.api.util;

import ricky.ceu.gtvoidtech.common.VTConfigHolder;

import static gregtech.api.capability.GregtechDataCodes.assignId;

public class VTDataCodes {

    public static final int BRONZE_MUFFLER_OBSTRUCTED = assignId();
    public static final int BRONZE_MUFFLER_ACTIVE = assignId(); // Наш собственный уникальный ID!
    public static final int SYNC_CASING_TIER = 100;
    public static final int VT_COMPONENT_TIERS = VTConfigHolder.startIDs.metaMachineId++;
}
