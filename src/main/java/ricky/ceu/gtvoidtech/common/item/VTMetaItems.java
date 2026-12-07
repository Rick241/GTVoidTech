package ricky.ceu.gtvoidtech.common.item;

import gregtech.api.items.metaitem.MetaItem;

import ricky.ceu.gtvoidtech.common.item.sealedCanisters.sealedCanister;

public class VTMetaItems {

    // =========Test item
    public static MetaItem<?>.MetaValueItem VOID_CORE;

    // =========Bedrock items
    public static MetaItem<?>.MetaValueItem MACERATED_BEDROCK_DEBRIS;
    public static MetaItem<?>.MetaValueItem BEDROCK_DEBRIS;
    public static MetaItem<?>.MetaValueItem BEDROCK_SHARDS;

    // =========Grinder disk
    public static MetaItem<?>.MetaValueItem CARBID_TUNGSTEN_GRINDER;

    // =========Circuits
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_PROCESSOR;
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_NANO_ASSEMBLY;
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_NANO_COMPUTER;
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_MAINFRAME;

    // =========SMD
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_CAPACITOR;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_DIODE;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_INDUCTOR;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_RESISTOR;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_TRANSISTOR;

    // =========Boule
    // =========Wafers & Boules
    public static MetaItem<?>.MetaValueItem GALLIUM_NITRIDE_BOULE;
    public static MetaItem<?>.MetaValueItem GALLIUM_NITRIDE_WAFER;
    public static MetaItem<?>.MetaValueItem QUANTUM_TUNNEL_WAFER; // Необязательно: пластина с чипами после лазера
    public static MetaItem<?>.MetaValueItem QUANTUM_TUNNEL_CHIP;  // Необязательно: нарезанный чип для UHV схем

    public static MetaItem<?>.MetaValueItem SEALED_STEEL_CANISTER;
    public static MetaItem<?>.MetaValueItem SEALED_TUNGSTEN_CELL;
    public static MetaItem<?>.MetaValueItem SEALED_VDA_CAPSULE;

    public static MetaItem<?>.MetaValueItem VOID_POLLEN_FILTER;

    public static void init() {
        VTMetaItem item = new VTMetaItem();
        item.setRegistryName("vt_meta_item");
        sealedCanister.init(item);
    }
}
