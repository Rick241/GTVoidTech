package ricky.ceu.gtvoidtech.common.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import ricky.ceu.gtvoidtech.GTVoidTech;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;

@Mod.EventBusSubscriber(modid = GTVoidTech.MODID)
public class VTToxicGasHandler {

    public static final DamageSource TOXIC_LEAK_DAMAGE = new DamageSource("gtvoidtech.toxic_leak")
            .setDamageBypassesArmor();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
        EntityPlayer player = event.player;
        if (player.isCreative() || player.isSpectator()) return;
        if (player.ticksExisted % 40 != 0) return;

        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            // Если это герметичный контейнер GTVoidTech — утечки нет!
            if (isSealedContainer(stack)) continue;

            IFluidHandlerItem handler = stack.getCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY, null);
            if (handler == null) continue;

            FluidStack drained = handler.drain(Integer.MAX_VALUE, false);
            if (drained == null || drained.amount <= 0) continue;

            if (isHazardousFluid(drained)) {
                player.addPotionEffect(new PotionEffect(MobEffects.POISON, 100, 1));
                player.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 120, 0));
                player.attackEntityFrom(TOXIC_LEAK_DAMAGE, 2.0f);
                if (player.ticksExisted % 120 == 0) {
                    TextComponentTranslation msg = new TextComponentTranslation("gtvoidtech.msg.toxic_leak");
                    msg.getStyle().setColor(TextFormatting.RED);
                    player.sendStatusMessage(msg, true);
                }
                break;
            }
        }
    }

    public static boolean isSealedContainer(ItemStack stack) {
        return stack.isItemEqual(VTMetaItems.SEALED_STEEL_CANISTER.getStackForm()) ||
                stack.isItemEqual(VTMetaItems.SEALED_TUNGSTEN_CELL.getStackForm()) ||
                stack.isItemEqual(VTMetaItems.SEALED_VDA_CAPSULE.getStackForm());
    }

    public static boolean isHazardousFluid(FluidStack fluid) {
        String name = fluid.getFluid().getName().toLowerCase();
        return fluid.isFluidEqual(VTMaterials.Silane.getFluid(1)) ||
                fluid.isFluidEqual(VTMaterials.Trimethylgallium.getFluid(1)) ||
                fluid.isFluidEqual(VTMaterials.SiliconTetrachloride.getFluid(1)) ||
                fluid.isFluidEqual(VTMaterials.Fluorobenzene.getFluid(1)) ||
                fluid.isFluidEqual(VTMaterials.DirtyArgon.getFluid(1)) || name.contains("radon") ||
                name.contains("plutonium") || name.contains("uranium") || name.contains("fluorine") ||
                name.contains("chlorine") || name.contains("mercury") || name.contains("radioactive");
    }
}
