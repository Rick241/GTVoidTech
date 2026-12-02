package ricky.ceu.gtvoidtech.common.item.behaviors;

import gregtech.api.items.metaitem.stats.IItemBehaviour;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import ricky.ceu.gtvoidtech.common.item.armor.ItemHazmatArmor;

import java.util.List;

import static com.cleanroommc.groovyscript.compat.vanilla.VanillaModule.player;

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


    @Override
    public void addInformation(ItemStack itemStack, List<String> lines) {
        lines.add(TextFormatting.DARK_PURPLE + I18n.format("metaitem.void_hazard.tooltip"));
    }
}
