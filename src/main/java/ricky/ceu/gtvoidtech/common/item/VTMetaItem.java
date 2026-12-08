package ricky.ceu.gtvoidtech.common.item;

import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

import gregtech.api.items.metaitem.MetaItem;
import gregtech.common.items.behaviors.TooltipBehavior;

import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;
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
        MACERATED_BEDROCK_DEBRIS = addItem(id++, "macerated_bedrock_debris")
                .addComponents(new VoidHazardBehavior(3.0F, 20));
        BEDROCK_DEBRIS = addItem(id++, "bedrock_debris")
                .addComponents(new VoidHazardBehavior(3.0F, 20));;
        BEDROCK_SHARDS = addItem(id++, "bedrock_shards")
                .addComponents(new VoidHazardBehavior(2.0F, 20));;
        CARBID_TUNGSTEN_GRINDER = addItem(id++, "carbid_tungsten_grinder");

        // =========Circuits

        UHV_CIRCUIT_PROCESSOR = addItem(id++, "uhv_circuit_processor").addComponents(new TooltipBehavior(
                list -> {
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.1"));
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.2"));
                }));
        UHV_CIRCUIT_NANO_ASSEMBLY = addItem(id++, "uhv_circuit_nano_assembly").addComponents(new TooltipBehavior(
                list -> {
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.1"));
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.2"));
                }));
        UHV_CIRCUIT_NANO_COMPUTER = addItem(id++, "uhv_circuit_nano_computer").addComponents(new TooltipBehavior(
                list -> {
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.1"));
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.2"));
                }));
        UHV_CIRCUIT_MAINFRAME = addItem(id++, "uhv_circuit_mainframe").addComponents(new TooltipBehavior(
                list -> {
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.1"));
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.2"));
                }));
        // =========SMD
        QUANTUM_TONNEL_SMD_CAPACITOR = addItem(id++, "quantum_tonnel_smd_capacitor");
        QUANTUM_TONNEL_SMD_DIODE = addItem(id++, "quantum_tonnel_smd_diode");
        QUANTUM_TONNEL_SMD_INDUCTOR = addItem(id++, "quantum_tonnel_smd_inductor");
        QUANTUM_TONNEL_SMD_RESISTOR = addItem(id++, "quantum_tonnel_smd_resistor");
        QUANTUM_TONNEL_SMD_TRANSISTOR = addItem(id++, "quantum_tonnel_smd_transistor");

        // =========Boule
        // =========Wafers & Boules
        GALLIUM_NITRIDE_BOULE = addItem(id++, "gallium_nitride_boule");
        GALLIUM_NITRIDE_WAFER = addItem(id++, "gallium_nitride_wafer");
        QUANTUM_TUNNEL_WAFER = addItem(id++, "quantum_tunnel_wafer");
        QUANTUM_TUNNEL_CHIP = addItem(id++, "quantum_tunnel_chip");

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
                    public void addInformation(net.minecraft.item.ItemStack itemStack, java.util.List<String> lines) {
                        int damage = itemStack.hasTagCompound() && itemStack.getTagCompound() != null ?
                                itemStack.getTagCompound().getInteger("Damage") : 0;
                        int remaining = Math.max(0, 64 - damage);
                        lines.add(net.minecraft.client.resources.I18n.format("metaitem.void_pollen_filter.tooltip.1"));
                        lines.add(net.minecraft.client.resources.I18n.format("metaitem.void_pollen_filter.durability",
                                remaining, 64));
                    }
                })
                .setMaxStackSize(1);
    }
}
