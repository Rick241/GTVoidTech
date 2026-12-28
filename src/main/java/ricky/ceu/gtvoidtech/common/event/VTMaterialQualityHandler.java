package ricky.ceu.gtvoidtech.common.event;

import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.stack.UnificationEntry;

import ricky.ceu.gtvoidtech.GTVoidTech;

@Mod.EventBusSubscriber(modid = GTVoidTech.MODID)
public class VTMaterialQualityHandler {

    public static final String QUALITY_TAG = "HasQuality";


    /**
     * Записывает уровень качества в ItemStack (0 = низкое, 1 = высокое, 2+ = сверхчистое)
     */
    public static ItemStack withQuality(ItemStack stack, int quality) {
        if (stack.isEmpty()) return stack;
        ItemStack copy = stack.copy();
        NBTTagCompound tag = copy.hasTagCompound() ? copy.getTagCompound() : new NBTTagCompound();
        if (tag != null) {
            tag.setInteger(QUALITY_TAG, quality);
            copy.setTagCompound(tag);
        }
        return copy;
    }

    /**
     * Возвращает уровень качества предмета (по умолчанию 0, если тега нет)
     */
    public static int getQuality(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTagCompound() || stack.getTagCompound() == null) {
            return 0;
        }
        return stack.getTagCompound().getInteger(QUALITY_TAG);
    }

    /**
     * Проверяет, принадлежит ли предмет к материалам GTVoidTech
     */
    public static boolean isVTMaterial(ItemStack stack) {
        UnificationEntry entry = OreDictUnifier.getUnificationEntry(stack);
        if (entry == null || entry.material == null) return false;
        Material mat = entry.material;
        return GTVoidTech.MODID.equals(mat.getModid());
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        // Показываем тултип, если у предмета явно задан тег Quality (для материалов VTMaterials)
        if (isVTMaterial(stack) && stack.hasTagCompound() && stack.getTagCompound() != null &&
                stack.getTagCompound().hasKey(QUALITY_TAG)) {
            int q = stack.getTagCompound().getInteger(QUALITY_TAG);
            if (q <= 0) {
                event.getToolTip().add(TextFormatting.RED + I18n.format("gtvoidtech.tooltip.quality.poor"));
            } else if (q == 1) {
                event.getToolTip().add(TextFormatting.GREEN + I18n.format("gtvoidtech.tooltip.quality.good"));
            } else {
                event.getToolTip().add(TextFormatting.AQUA + I18n.format("gtvoidtech.tooltip.quality.ultra", q));
            }
        }
    }

    public static ItemStack withQuality(ItemStack stack, boolean hasQuality) {
        if (stack.isEmpty()) return stack;
        ItemStack copy = stack.copy();
        NBTTagCompound tag = copy.hasTagCompound() ? copy.getTagCompound() : new NBTTagCompound();
        tag.setBoolean(QUALITY_TAG, hasQuality);
        copy.setTagCompound(tag);
        return copy;
    }

    public static boolean hasQuality(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTagCompound()
                && stack.getTagCompound() != null
                && stack.getTagCompound().getBoolean(QUALITY_TAG);
    }
}
