package ricky.ceu.gtvoidtech.common.item;

import gregtech.api.items.metaitem.MetaItem;

public class VTMetaItems {

    //=========Test item
    public static MetaItem<?>.MetaValueItem VOID_CORE;

    //=========Bedrock items
    public static MetaItem<?>.MetaValueItem MACERATED_BEDROCK_DEBRIS;
    public static MetaItem<?>.MetaValueItem BEDROCK_DEBRIS;
    public static MetaItem<?>.MetaValueItem BEDROCK_SHARDS;

    //=========Grinder disk
    public static MetaItem<?>.MetaValueItem CARBID_TUNGSTEN_GRINDER;


    //=========Circuits
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_PROCESSOR;
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_NANO_ASSEMBLY;
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_NANO_COMPUTER;
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_MAINFRAME;

    //=========SMD
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_CAPACITOR;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_DIODE;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_INDUCTOR;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_RESISTOR;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_TRANSISTOR;

    public static void init() {
        VTMetaItem item = new VTMetaItem();
        item.setRegistryName("vt_meta_item");
    }
}
