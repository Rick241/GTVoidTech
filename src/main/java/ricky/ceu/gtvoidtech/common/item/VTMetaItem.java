package ricky.ceu.gtvoidtech.common.item;

import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

import gregtech.common.items.behaviors.TooltipBehavior;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import gregtech.api.items.metaitem.MetaItem;
import gregtech.api.items.metaitem.StandardMetaItem;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;
import gregtech.common.items.behaviors.TooltipBehavior;
import ricky.ceu.gtvoidtech.common.item.behaviors.AbrasiveDropBehavior;
import ricky.ceu.gtvoidtech.common.item.behaviors.VoidHazardBehavior;

import java.util.List;

public class VTMetaItem extends StandardMetaItem {


    public static int id = VTConfigHolder.startIDs.customMaterialId;

    public VTMetaItem() {
        super();
        setCreativeTab(GTApi.TAB_VT);

    }



    @Override
    public ResourceLocation createItemModelPath(MetaItem<?>.MetaValueItem metaValueItem, String postfix) {
        return GTVoidTechUtil.vtid(this.formatModelPath(metaValueItem) + postfix);
    }

    @Override
    public void registerSubItems() {
        VOID_CORE = addItem(id++,                 "void_core");
        MACERATED_BEDROCK_DEBRIS = addItem(id++, "macerated_bedrock_debris")
                .addComponents(new VoidHazardBehavior(3.0F, 20));
        BEDROCK_DEBRIS = addItem(id++,            "bedrock_debris")
                .addComponents(new VoidHazardBehavior(3.0F, 20));;
        BEDROCK_SHARDS = addItem(id++,            "bedrock_shards")
                .addComponents(new VoidHazardBehavior(2.0F, 20));;
        CARBID_TUNGSTEN_GRINDER = addItem(id++,   "carbid_tungsten_grinder");

        //=========Circuits

        UHV_CIRCUIT_PROCESSOR = addItem(id++,     "uhv_circuit_processor").addComponents(new TooltipBehavior(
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
        UHV_CIRCUIT_MAINFRAME = addItem(id++,     "uhv_circuit_mainframe").addComponents(new TooltipBehavior(
                list -> {
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.1"));
                    list.add(I18n.format("metaitem.uhv_circuit_processor.tooltip.2"));
                }));
        //=========SMD
        QUANTUM_TONNEL_SMD_CAPACITOR = addItem(id++, "quantum_tonnel_smd_capacitor");
        QUANTUM_TONNEL_SMD_DIODE = addItem(id++, "quantum_tonnel_smd_diode");
        QUANTUM_TONNEL_SMD_INDUCTOR = addItem(id++, "quantum_tonnel_smd_inductor");
        QUANTUM_TONNEL_SMD_RESISTOR = addItem(id++, "quantum_tonnel_smd_resistor");
        QUANTUM_TONNEL_SMD_TRANSISTOR = addItem(id++, "quantum_tonnel_smd_transistor");

        //=========Boule
        //=========Wafers & Boules
        GALLIUM_NITRIDE_BOULE = addItem(id++, "gallium_nitride_boule");
        GALLIUM_NITRIDE_WAFER = addItem(id++, "gallium_nitride_wafer");
        QUANTUM_TUNNEL_WAFER = addItem(id++,  "quantum_tunnel_wafer");
        QUANTUM_TUNNEL_CHIP = addItem(id++,   "quantum_tunnel_chip");

    }

}
