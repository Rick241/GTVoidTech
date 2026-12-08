package ricky.ceu.gtvoidtech.common.item.behaviors;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

import gregtech.api.items.metaitem.MetaItem;
import gregtech.api.items.metaitem.stats.IItemBehaviour;

import ricky.ceu.gtvoidtech.common.item.armor.ItemHazmatArmor;

public class VoidHazardBehavior implements IItemBehaviour {

    // Собственный источник урона (обходит броню)
    public static final DamageSource VOID_HAZARD = new DamageSource("void_hazard").setDamageBypassesArmor();

    private final float damage;
    private final int intervalTicks;

    /**
     * @param damage        Урон в половинах сердец (2.0F = 1 сердце)
     * @param intervalTicks Интервал нанесения урона в тиках (20 тиков = 1 секунда)
     */
    public VoidHazardBehavior(float damage, int intervalTicks) {
        this.damage = damage;
        this.intervalTicks = intervalTicks;
    }

    @Override
    public void onUpdate(ItemStack itemStack, Entity entity) {
        if (entity.world.isRemote || !(entity instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;

        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        boolean isInHand = player.getHeldItemMainhand() == itemStack || player.getHeldItemOffhand() == itemStack;

        if (isInHand && player.ticksExisted % intervalTicks == 0) {
            if (ItemHazmatArmor.isWearingFullHazmat(player)) {
                ItemHazmatArmor.damageHazmatSuit(player, 1);
            } else {
                player.attackEntityFrom(VOID_HAZARD, damage);
            }
        }
    }

    // =========================================================================
    // Проверка всего инвентаря на токсичные газы/жидкости (вызывается из VTHazardEventHandler)
    // =========================================================================
    public static void checkPlayerInventory(EntityPlayer player) {
        if (player.world.isRemote || player.isCreative() || player.isSpectator()) {
            return;
        }

        boolean hasFullHazmat = ItemHazmatArmor.isWearingFullHazmat(player);

        for (ItemStack stack : player.inventory.mainInventory) {
            if (checkStackHazard(player, stack, hasFullHazmat)) return;
        }
        for (ItemStack stack : player.inventory.offHandInventory) {
            if (checkStackHazard(player, stack, hasFullHazmat)) return;
        }
    }

    private static boolean checkStackHazard(EntityPlayer player, ItemStack stack, boolean hasFullHazmat) {
        if (stack.isEmpty()) return false;

        FluidStack fluidStack = FluidUtil.getFluidContained(stack);
        if (fluidStack == null) return false;

        String fluidName = fluidStack.getFluid().getName();
        int hazardLevel = getFluidHazardLevel(fluidName);
        if (hazardLevel <= 0) return false;

        // 1. Герметичный контейнер (SealedContainerBehavior) защищает от ВСЕГО, включая Силан
        if (isProtectedByContainer(stack, hazardLevel)) {
            return false;
        }

        // 2. Пирофорные газы (Силан) самовоспламеняются — химзащита НЕ спасает!
        if (fluidName.contains("silane")) {
            player.setFire(5); // Поджигаем игрока на 5 секунд
            player.attackEntityFrom(VOID_HAZARD, 4.0F);
            if (hasFullHazmat) {
                ItemHazmatArmor.damageHazmatSuit(player, 3); // Сильный износ костюма от огня
            }
            return true;
        }

        // 3. От остальных газов (OsO4, RuO4 и др.) полный сет химзащиты спасает
        if (hasFullHazmat) {
            ItemHazmatArmor.damageHazmatSuit(player, 1);
            return true;
        }

        if (hazardLevel >= 2) {
            player.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 100, 0));
            player.addPotionEffect(new PotionEffect(MobEffects.WITHER, 100, 1));
            player.attackEntityFrom(VOID_HAZARD, 4.0F);
        } else {
            player.addPotionEffect(new PotionEffect(MobEffects.POISON, 80, 0));
            player.attackEntityFrom(VOID_HAZARD, 2.0F);
        }
        return true;
    }

    private static boolean isProtectedByContainer(ItemStack stack, int requiredTier) {
        if (stack.getItem() instanceof MetaItem) {
            MetaItem<?>.MetaValueItem valueItem = ((MetaItem<?>) stack.getItem()).getItem(stack);
            if (valueItem != null) {
                for (IItemBehaviour behaviour : valueItem.getBehaviours()) {
                    if (behaviour instanceof SealedContainerBehavior) {
                        return ((SealedContainerBehavior) behaviour).getMaxHazardTier() >= requiredTier;
                    }
                }
            }
        }
        return false;
    }

    private static int getFluidHazardLevel(String name) {
        if (name == null) return 0;
        // Пирофорные и смертельно опасные газы (2-й класс)
        if (name.contains("silane") || name.contains("osmium_tetroxide") || name.contains("ruthenium_tetroxide")) {
            return 2;
        }
        // Едкие газы (1-й класс)
        if (name.contains("dirty_argon") || name.contains("chlorine") || name.contains("hydrofluoric")) {
            return 1;
        }
        return 0;
    }

    @Override
    public void addInformation(ItemStack itemStack, List<String> lines) {
        lines.add(TextFormatting.DARK_PURPLE + I18n.format("metaitem.void_hazard.tooltip"));
    }
}
