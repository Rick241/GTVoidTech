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

import java.util.List;

public class VTMetaItem extends StandardMetaItem {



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
        VOID_CORE = addItem(VTConfigHolder.startIDs.metaItemCustomId++, "void_core");
        MACERATED_BEDROCK_DEBRIS = addItem(VTConfigHolder.startIDs.metaItemCustomId++, "macerated_bedrock_debris");
        BEDROCK_DEBRIS = addItem(VTConfigHolder.startIDs.metaItemCustomId++, "bedrock_debris");
        CARBID_TUNGSTEN_GRINDER = addItem(VTConfigHolder.startIDs.metaItemCustomId++, "carbid_tungsten_grinder");
        BEDROCK_SHARDS = addItem(VTConfigHolder.startIDs.metaItemCustomId++, "bedrock_shards");
    }
}
