package ricky.ceu.gtvoidtech.common.item.armor;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.Nullable;

import ricky.ceu.gtvoidtech.api.GTApi;

public class ItemHazmatArmor extends ItemArmor {

    // Материал брони: текстура "gtvoidtech:hazmat", базовая прочность 15 (~165-240 ед.), слабая физ. защита
    public static final ArmorMaterial HAZMAT_MATERIAL = EnumHelper.addArmorMaterial(
            "VT_HAZMAT",
            "gtvoidtech:hazmat",
            15,
            new int[] { 1, 2, 3, 1 },
            5,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
            0.0F);

    public ItemHazmatArmor(String name, EntityEquipmentSlot equipmentSlot) {
        super(HAZMAT_MATERIAL, 0, equipmentSlot);
        setRegistryName("gtvoidtech", name);
        setTranslationKey("gtvoidtech." + name);
        setCreativeTab(GTApi.TAB_VT);
    }

    /**
     * Проверяет, надет ли на игрока полный комплект нашей брони Hazmat
     */
    public static boolean isWearingFullHazmat(EntityPlayer player) {
        for (ItemStack armorStack : player.getArmorInventoryList()) {
            if (armorStack.isEmpty() || !(armorStack.getItem() instanceof ItemHazmatArmor)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Наносит урон прочности всем 4 частям костюма при контакте с опасной материей
     */
    public static void damageHazmatSuit(EntityPlayer player, int damageAmount) {
        EntityPlayerMP playerMP = (player instanceof EntityPlayerMP) ? (EntityPlayerMP) player : null;

        for (ItemStack armorStack : player.getArmorInventoryList()) {
            if (!armorStack.isEmpty() && armorStack.getItem() instanceof ItemHazmatArmor) {
                // attemptDamageItem автоматически проверяет уровень зачарования Unbreaking (Прочность)
                if (armorStack.attemptDamageItem(damageAmount, player.getRNG(), playerMP)) {
                    player.renderBrokenItemStack(armorStack);
                    armorStack.shrink(1);
                }
            }
        }
    }

    // Внутри класса ItemHazmatArmor:
    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        int maxDamage = stack.getMaxDamage();
        int currentDurability = maxDamage - stack.getItemDamage();

        // Выбираем цвет в зависимости от остатка прочности
        TextFormatting color = TextFormatting.GREEN;
        if (currentDurability < maxDamage * 0.25) {
            color = TextFormatting.RED;
        } else if (currentDurability < maxDamage * 0.5) {
            color = TextFormatting.YELLOW;
        }

        tooltip.add(TextFormatting.GRAY + I18n.format("item.gtvoidtech.hazmat.tooltip.protection"));
        tooltip.add(TextFormatting.GRAY + I18n.format("item.gtvoidtech.hazmat.tooltip.durability") + " " + color +
                currentDurability + TextFormatting.GRAY + " / " + maxDamage);
    }
}
