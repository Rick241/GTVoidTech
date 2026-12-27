package ricky.ceu.gtvoidtech.common.item;

import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

import gregtech.api.GTValues;
import gregtech.api.items.metaitem.ElectricStats;
import gregtech.api.items.metaitem.MetaItem;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.common.items.behaviors.TooltipBehavior;

import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.util.CircuitImprintHelper;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;
import ricky.ceu.gtvoidtech.common.item.behaviors.AntimatterCellBehavior;
import ricky.ceu.gtvoidtech.common.item.behaviors.VoidHazardBehavior;

public class VTMetaItem extends MetaItem<VTMetaItem.VTMetaValueItem> {

    public static int id = VTConfigHolder.startIDs.customMaterialId;

    public VTMetaItem() {
        super((short) 0);
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    protected VTMetaValueItem constructMetaValueItem(short metaValue, String unlocalizedName) {
        return new VTMetaValueItem(metaValue, unlocalizedName);
    }

    @Override
    public ResourceLocation createItemModelPath(VTMetaValueItem metaValueItem, String postfix) {
        return GTVoidTechUtil.vtid(this.formatModelPath(metaValueItem) + postfix);
    }

    public class VTMetaValueItem extends MetaItem<VTMetaValueItem>.MetaValueItem {

        protected VTMetaValueItem(int metaValue, String unlocalizedName) {
            super(metaValue, unlocalizedName);
        }
    }

    @Override
    public void registerSubItems() {
        VOID_CORE = addItem(id++, "void_core");
        ANTIMATTER_CONTAINMENT_CELL = addItem(id++, "antimatter_containment_cell")
                .setMaxStackSize(1)
                .addComponents(
                        ElectricStats.createRechargeableBattery(
                                AntimatterCellBehavior.MAX_CHARGE_EU,
                                GTValues.UHV),
                        new AntimatterCellBehavior());
        this.addPropertyOverride(new ResourceLocation("gtvoidtech", "filled"),
                (stack, worldIn, entityIn) -> AntimatterCellBehavior.getAntimatterAmount(stack) > 0 ? 1.0F : 0.0F);

        MACERATED_BEDROCK_DEBRIS = addItem(id++, "macerated_bedrock_debris")
                .addComponents(new VoidHazardBehavior(3.0F, 20));
        BEDROCK_DEBRIS = addItem(id++, "bedrock_debris")
                .addComponents(new VoidHazardBehavior(3.0F, 20));;
        BEDROCK_SHARDS = addItem(id++, "bedrock_shards")
                .addComponents(new VoidHazardBehavior(2.0F, 20));;
        CARBID_TUNGSTEN_GRINDER = addItem(id++, "carbid_tungsten_grinder");

        SEALED_STEEL_CANISTER = addItem(id++, "sealed_steel_canister");
        SEALED_TUNGSTEN_CELL = addItem(id++, "sealed_tungsten_canister");
        SEALED_VDA_CAPSULE = addItem(id++, "sealed_vda_canister");

        // =========UEV Bio & Hybrid Intermediates
        // =========UEV Bio & Hybrid Intermediates
        MOLECULAR_NEUROMORPHIC_CHIP = addItem(id++, "molecular_neuromorphic_chip");
        DNA_MEMORY_CHIP = addItem(id++, "dna_memory_chip");
        SU8_OPTICAL_WAVEGUIDE = addItem(id++, "su8_optical_waveguide");
        FLEXIBLE_POLYIMIDE_BOARD = addItem(id++, "flexible_polyimide_board");
        MEMRISTOR_CROSSBAR_MATRIX = addItem(id++, "memristor_crossbar_matrix");
        DNA_ORIGAMI_SCAFFOLD = addItem(id++, "dna_origami_scaffold");
        CU_DIAMOND_HEATSINK = addItem(id++, "cu_diamond_heatsink");
        BIOWARE_BOARD = addItem(id++, "bioware_board");
        BIOWARE_PRINTED_BOARD = addItem(id++, "bioware_printed_board");
        SU8_COATED_POLYIMIDE = addItem(id++, "su8_coated_polyimide");
        UNSTABLE_STAR = addItem(id++, "unstable_star");

        // =========Circuits

        UHV_CIRCUIT_PROCESSOR = addItem(id++, "uhv_circuit_processor")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.ZPM).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.1"));
                            list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.2"));
                        }));

        UHV_CIRCUIT_NANO_ASSEMBLY = addItem(id++, "uhv_circuit_nano_assembly")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.uhv_circuit_nano_assembly.tooltip.1"));
                            list.add(I18n.format("metaitem.uhv_circuit_nano_assembly.tooltip.2"));
                        }));

        UHV_CIRCUIT_NANO_COMPUTER = addItem(id++, "uhv_circuit_nano_computer")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UHV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.uhv_circuit_nano_computer.tooltip.1"));
                            list.add(I18n.format("metaitem.uhv_circuit_nano_computer.tooltip.2"));
                        }));

        UHV_CIRCUIT_MAINFRAME = addItem(id++, "uhv_circuit_mainframe")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UEV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.uhv_circuit_mainframe.tooltip.1"));
                            list.add(I18n.format("metaitem.uhv_circuit_mainframe.tooltip.2"));
                        }));

        // BIOWARE CIRCUITS
        BIOWARE_CIRCUIT_PROCESSOR = addItem(id++, "bioware_circuit_processor")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.bioware_circuit_processor.tooltip.1"));
                            list.add(I18n.format("metaitem.bioware_circuit_processor.tooltip.2"));
                        }));

        BIOWARE_CIRCUIT_NANO_ASSEMBLY = addItem(id++, "bioware_circuit_nano_assembly")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UHV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.bioware_circuit_nano_assembly.tooltip.1"));
                            list.add(I18n.format("metaitem.bioware_circuit_nano_assembly.tooltip.2"));
                        }));

        BIOWARE_CIRCUIT_NANO_COMPUTER = addItem(id++, "bioware_circuit_nano_computer")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UEV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.bioware_circuit_nano_computer.tooltip.1"));
                            list.add(I18n.format("metaitem.bioware_circuit_nano_computer.tooltip.2"));
                        }));

        BIOWARE_CIRCUIT_MAINFRAME = addItem(id++, "bioware_circuit_mainframe")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UIV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.bioware_circuit_mainframe.tooltip.1"));
                            list.add(I18n.format("metaitem.bioware_circuit_mainframe.tooltip.2"));
                        }));

        // OPTICAL CIRCUITS
        OPTICAL_CIRCUIT_PROCESSOR = addItem(id++, "optical_circuit_processor")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UHV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.optical_circuit_processor.tooltip.1"));
                            list.add(I18n.format("metaitem.optical_circuit_processor.tooltip.2"));
                        }));

        OPTICAL_CIRCUIT_NANO_ASSEMBLY = addItem(id++, "optical_circuit_nano_assembly")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UEV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.optical_circuit_nano_assembly.tooltip.1"));
                            list.add(I18n.format("metaitem.optical_circuit_nano_assembly.tooltip.2"));
                        }));

        OPTICAL_CIRCUIT_NANO_COMPUTER = addItem(id++, "optical_circuit_nano_computer")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UIV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.optical_circuit_nano_computer.tooltip.1"));
                            list.add(I18n.format("metaitem.optical_circuit_nano_computer.tooltip.2"));
                        }));

        OPTICAL_CIRCUIT_MAINFRAME = addItem(id++, "optical_circuit_mainframe")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UXV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.optical_circuit_mainframe.tooltip.1"));
                            list.add(I18n.format("metaitem.optical_circuit_mainframe.tooltip.2"));
                        }));

        // EXOTIC CIRCUITS
        EXOTIC_CIRCUIT_PROCESSOR = addItem(id++, "exotic_circuit_processor")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UEV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.exotic_circuit_processor.tooltip.1"));
                            list.add(I18n.format("metaitem.exotic_circuit_processor.tooltip.2"));
                        }));

        EXOTIC_CIRCUIT_NANO_ASSEMBLY = addItem(id++, "exotic_circuit_nano_assembly")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UIV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.exotic_circuit_nano_assembly.tooltip.1"));
                            list.add(I18n.format("metaitem.exotic_circuit_nano_assembly.tooltip.2"));
                        }));

        EXOTIC_CIRCUIT_NANO_COMPUTER = addItem(id++, "exotic_circuit_nano_computer")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UXV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.exotic_circuit_nano_computer.tooltip.1"));
                            list.add(I18n.format("metaitem.exotic_circuit_nano_computer.tooltip.2"));
                        }));

        EXOTIC_CIRCUIT_MAINFRAME = addItem(id++, "exotic_circuit_mainframe")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.OpV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.exotic_circuit_mainframe.tooltip.1"));
                            list.add(I18n.format("metaitem.exotic_circuit_mainframe.tooltip.2"));
                        }));

        // SINGULARITY CIRCUITS
        SINGULARITY_CIRCUIT_PROCESSOR = addItem(id++, "singularity_circuit_processor")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UIV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.singularity_circuit_processor.tooltip.1"));
                            list.add(I18n.format("metaitem.singularity_circuit_processor.tooltip.2"));
                        }));
        SINGULARITY_CIRCUIT_NANO_ASSEMBLY = addItem(id++, "singularity_circuit_nano_assembly")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.UXV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.singularity_circuit_nano_assembly.tooltip.1"));
                            list.add(I18n.format("metaitem.singularity_circuit_nano_assembly.tooltip.2"));
                        }));
        SINGULARITY_CIRCUIT_NANO_COMPUTER = addItem(id++, "singularity_circuit_nano_computer")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.OpV).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.singularity_circuit_nano_computer.tooltip.1"));
                            list.add(I18n.format("metaitem.singularity_circuit_nano_computer.tooltip.2"));
                        }));
        SINGULARITY_CIRCUIT_MAINFRAME = addItem(id++, "singularity_circuit_mainframe")
                .setUnificationData(OrePrefix.circuit, MarkerMaterials.Tier.MAX).addComponents(new TooltipBehavior(
                        list -> {
                            list.add(I18n.format("metaitem.singularity_circuit_mainframe.tooltip.1"));
                            list.add(I18n.format("metaitem.singularity_circuit_mainframe.tooltip.2"));
                        }));
        // =========SMD QUANTUM
        QUANTUM_TONNEL_SMD_CAPACITOR = addItem(id++, "quantum_tonnel_smd_capacitor");
        QUANTUM_TONNEL_SMD_DIODE = addItem(id++, "quantum_tonnel_smd_diode");
        QUANTUM_TONNEL_SMD_INDUCTOR = addItem(id++, "quantum_tonnel_smd_inductor");
        QUANTUM_TONNEL_SMD_RESISTOR = addItem(id++, "quantum_tonnel_smd_resistor");
        QUANTUM_TONNEL_SMD_TRANSISTOR = addItem(id++, "quantum_tonnel_smd_transistor");
        // =========SMD BIOWARE
        BIOWARE_SMD_CAPACITOR = addItem(id++, "bioware_smd_capacitor");
        BIOWARE_SMD_DIODE = addItem(id++, "bioware_smd_diode");
        BIOWARE_SMD_INDUCTOR = addItem(id++, "bioware_smd_inductor");
        BIOWARE_SMD_RESISTOR = addItem(id++, "bioware_smd_resistor");
        BIOWARE_SMD_TRANSISTOR = addItem(id++, "bioware_smd_transistor");
        // =========SMD OPTICAL
        OPTICAL_SMD_CAPACITOR = addItem(id++, "optical_smd_capacitor");
        OPTICAL_SMD_DIODE = addItem(id++, "optical_smd_diode");
        OPTICAL_SMD_INDUCTOR = addItem(id++, "optical_smd_inductor");
        OPTICAL_SMD_RESISTOR = addItem(id++, "optical_smd_resistor");
        OPTICAL_SMD_TRANSISTOR = addItem(id++, "optical_smd_transistor");
        // =========SMD EXOTIC
        EXOTIC_SMD_CAPACITOR = addItem(id++, "exotic_smd_capacitor");
        EXOTIC_SMD_DIODE = addItem(id++, "exotic_smd_diode");
        EXOTIC_SMD_INDUCTOR = addItem(id++, "exotic_smd_inductor");
        EXOTIC_SMD_RESISTOR = addItem(id++, "exotic_smd_resistor");
        EXOTIC_SMD_TRANSISTOR = addItem(id++, "exotic_smd_transistor");
        // =========Boule
        // =========Wafers & Boules
        GALLIUM_NITRIDE_BOULE = addItem(id++, "gallium_nitride_boule");
        GALLIUM_NITRIDE_WAFER = addItem(id++, "gallium_nitride_wafer");
        QUANTUM_TUNNEL_WAFER = addItem(id++, "quantum_tunnel_wafer");
        QUANTUM_TUNNEL_CHIP = addItem(id++, "quantum_tunnel_chip");

        // =========UIV Optical Intermediates
        OPTICAL_BOARD = addItem(id++, "optical_board");
        OPTICAL_PRINTED_BOARD = addItem(id++, "optical_printed_board");
        PHOTONIC_CRYSTAL_WAFER = addItem(id++, "photonic_crystal_wafer");
        OPTICAL_CENTRAL_PROCESSING_UNIT = addItem(id++, "optical_central_processing_unit");
        LASER_DIODE_ARRAY = addItem(id++, "laser_diode_array");
        OPTICAL_WAVEGUIDE_COUPLER = addItem(id++, "optical_waveguide_coupler");

        // Фильтр пустотной пыльцы
        VOID_POLLEN_FILTER = addItem(id++, "void_pollen_filter")
                .addComponents(new gregtech.api.items.metaitem.stats.IItemDurabilityManager() {

                    @Override
                    public double getDurabilityForDisplay(net.minecraft.item.ItemStack itemStack) {
                        int damage = itemStack.hasTagCompound() && itemStack.getTagCompound() != null ?
                                itemStack.getTagCompound().getInteger("Damage") : 0;
                        // В GTCEu 1.0 = полный запас прочности, 0.0 = сломан
                        return Math.max(0.0, (64.0 - damage) / 64.0);
                    }

                    public int getRGBDurabilityForDisplay(net.minecraft.item.ItemStack itemStack) {
                        double durability = getDurabilityForDisplay(itemStack);
                        return net.minecraft.util.math.MathHelper.hsvToRGB((float) (durability / 3.0), 1.0F, 1.0F);
                    }

                    @Override
                    public boolean showEmptyBar(net.minecraft.item.ItemStack itemStack) {
                        return true;
                    }

                    @Override
                    public boolean showFullBar(net.minecraft.item.ItemStack itemStack) {
                        return false;
                    }
                }, new gregtech.api.items.metaitem.stats.IItemBehaviour() {

                    @Override
                    public void addInformation(net.minecraft.item.ItemStack itemStack, java.util.List lines) {
                        int damage = itemStack.hasTagCompound() && itemStack.getTagCompound() != null ?
                                itemStack.getTagCompound().getInteger("Damage") : 0;
                        int remaining = Math.max(0, 64 - damage);
                        lines.add(net.minecraft.client.resources.I18n.format("metaitem.void_pollen_filter.tooltip.1"));
                        lines.add(net.minecraft.client.resources.I18n.format("metaitem.void_pollen_filter.durability",
                                remaining, 64));
                    }
                })
                .setMaxStackSize(1);

        CIRCUIT_SLICE = addItem(id++, "circuit_slice")
                .addComponents(new CircuitImprintHelper());

        CIRCUIT_IMPRINT = addItem(id++, "circuit_imprint")
                .setMaxStackSize(1)
                .addComponents(new CircuitImprintHelper());
    }
}
