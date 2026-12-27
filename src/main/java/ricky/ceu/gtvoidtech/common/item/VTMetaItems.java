package ricky.ceu.gtvoidtech.common.item;

import gregtech.api.items.metaitem.MetaItem;

public class VTMetaItems {

    public static VTMetaItem VT_META_ITEM;

    public static MetaItem<?>.MetaValueItem ANTIMATTER_CONTAINMENT_CELL;

    public static MetaItem<?>.MetaValueItem CIRCUIT_SLICE;
    public static MetaItem<?>.MetaValueItem CIRCUIT_IMPRINT;

    public static MetaItem<?>.MetaValueItem VOID_CORE;
    public static MetaItem<?>.MetaValueItem MACERATED_BEDROCK_DEBRIS;
    public static MetaItem<?>.MetaValueItem BEDROCK_DEBRIS;
    public static MetaItem<?>.MetaValueItem BEDROCK_SHARDS;
    public static MetaItem<?>.MetaValueItem CARBID_TUNGSTEN_GRINDER;
    public static MetaItem<?>.MetaValueItem VOID_POLLEN_FILTER;

    // Boules, Wafers & Chips
    public static MetaItem<?>.MetaValueItem GALLIUM_NITRIDE_BOULE;
    public static MetaItem<?>.MetaValueItem GALLIUM_NITRIDE_WAFER;
    public static MetaItem<?>.MetaValueItem QUANTUM_TUNNEL_WAFER;
    public static MetaItem<?>.MetaValueItem QUANTUM_TUNNEL_CHIP;

    // Entropic Circuits (UHV Line)
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_PROCESSOR;
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_NANO_ASSEMBLY;
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_NANO_COMPUTER;
    public static MetaItem<?>.MetaValueItem UHV_CIRCUIT_MAINFRAME;

    // Bioware Circuits
    public static MetaItem<?>.MetaValueItem BIOWARE_CIRCUIT_PROCESSOR;
    public static MetaItem<?>.MetaValueItem BIOWARE_CIRCUIT_NANO_ASSEMBLY;
    public static MetaItem<?>.MetaValueItem BIOWARE_CIRCUIT_NANO_COMPUTER;
    public static MetaItem<?>.MetaValueItem BIOWARE_CIRCUIT_MAINFRAME;

    // Optical Circuits
    public static MetaItem<?>.MetaValueItem OPTICAL_CIRCUIT_PROCESSOR;
    public static MetaItem<?>.MetaValueItem OPTICAL_CIRCUIT_NANO_ASSEMBLY;
    public static MetaItem<?>.MetaValueItem OPTICAL_CIRCUIT_NANO_COMPUTER;
    public static MetaItem<?>.MetaValueItem OPTICAL_CIRCUIT_MAINFRAME;

    // Exotic Circuits
    public static MetaItem<?>.MetaValueItem EXOTIC_CIRCUIT_PROCESSOR;
    public static MetaItem<?>.MetaValueItem EXOTIC_CIRCUIT_NANO_ASSEMBLY;
    public static MetaItem<?>.MetaValueItem EXOTIC_CIRCUIT_NANO_COMPUTER;
    public static MetaItem<?>.MetaValueItem EXOTIC_CIRCUIT_MAINFRAME;

    // Singularity Circuits
    public static MetaItem<?>.MetaValueItem SINGULARITY_CIRCUIT_PROCESSOR;
    public static MetaItem<?>.MetaValueItem SINGULARITY_CIRCUIT_NANO_ASSEMBLY;
    public static MetaItem<?>.MetaValueItem SINGULARITY_CIRCUIT_NANO_COMPUTER;
    public static MetaItem<?>.MetaValueItem SINGULARITY_CIRCUIT_MAINFRAME;

    // SMD Quantum
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_CAPACITOR;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_DIODE;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_INDUCTOR;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_RESISTOR;
    public static MetaItem<?>.MetaValueItem QUANTUM_TONNEL_SMD_TRANSISTOR;

    // SMD Bioware
    public static MetaItem<?>.MetaValueItem BIOWARE_SMD_CAPACITOR;
    public static MetaItem<?>.MetaValueItem BIOWARE_SMD_DIODE;
    public static MetaItem<?>.MetaValueItem BIOWARE_SMD_INDUCTOR;
    public static MetaItem<?>.MetaValueItem BIOWARE_SMD_RESISTOR;
    public static MetaItem<?>.MetaValueItem BIOWARE_SMD_TRANSISTOR;

    // SMD Optical
    public static MetaItem<?>.MetaValueItem OPTICAL_SMD_CAPACITOR;
    public static MetaItem<?>.MetaValueItem OPTICAL_SMD_DIODE;
    public static MetaItem<?>.MetaValueItem OPTICAL_SMD_INDUCTOR;
    public static MetaItem<?>.MetaValueItem OPTICAL_SMD_RESISTOR;
    public static MetaItem<?>.MetaValueItem OPTICAL_SMD_TRANSISTOR;

    // SMD Exotic
    public static MetaItem<?>.MetaValueItem EXOTIC_SMD_CAPACITOR;
    public static MetaItem<?>.MetaValueItem EXOTIC_SMD_DIODE;
    public static MetaItem<?>.MetaValueItem EXOTIC_SMD_INDUCTOR;
    public static MetaItem<?>.MetaValueItem EXOTIC_SMD_RESISTOR;
    public static MetaItem<?>.MetaValueItem EXOTIC_SMD_TRANSISTOR;

    public static MetaItem<?>.MetaValueItem SEALED_STEEL_CANISTER;
    public static MetaItem<?>.MetaValueItem SEALED_TUNGSTEN_CELL;
    public static MetaItem<?>.MetaValueItem SEALED_VDA_CAPSULE;

    // UEV Bio & Hybrid Intermediates
    public static MetaItem<?>.MetaValueItem MOLECULAR_NEUROMORPHIC_CHIP;
    public static MetaItem<?>.MetaValueItem DNA_MEMORY_CHIP;
    public static MetaItem<?>.MetaValueItem SU8_OPTICAL_WAVEGUIDE;
    public static MetaItem<?>.MetaValueItem FLEXIBLE_POLYIMIDE_BOARD;
    public static MetaItem<?>.MetaValueItem MEMRISTOR_CROSSBAR_MATRIX;
    public static MetaItem<?>.MetaValueItem DNA_ORIGAMI_SCAFFOLD;
    public static MetaItem<?>.MetaValueItem CU_DIAMOND_HEATSINK;
    public static MetaItem<?>.MetaValueItem BIOWARE_BOARD;
    public static MetaItem<?>.MetaValueItem BIOWARE_PRINTED_BOARD;
    public static MetaItem<?>.MetaValueItem SU8_COATED_POLYIMIDE;
    public static MetaItem<?>.MetaValueItem UNSTABLE_STAR;

    // UIV Optical Intermediates
    public static MetaItem<?>.MetaValueItem OPTICAL_BOARD;
    public static MetaItem<?>.MetaValueItem OPTICAL_PRINTED_BOARD;
    public static MetaItem<?>.MetaValueItem PHOTONIC_CRYSTAL_WAFER;
    public static MetaItem<?>.MetaValueItem OPTICAL_CENTRAL_PROCESSING_UNIT;
    public static MetaItem<?>.MetaValueItem LASER_DIODE_ARRAY;
    public static MetaItem<?>.MetaValueItem OPTICAL_WAVEGUIDE_COUPLER;

    public static void init() {
        VT_META_ITEM = new VTMetaItem();
        VT_META_ITEM.setRegistryName("vt_meta_item");
    }
}
