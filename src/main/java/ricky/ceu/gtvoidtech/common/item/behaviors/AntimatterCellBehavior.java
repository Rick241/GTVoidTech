package ricky.ceu.gtvoidtech.common.item.behaviors;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.FluidTankProperties;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.GTValues;
import gregtech.api.capability.GregtechCapabilities;
import gregtech.api.capability.IElectricItem;
import gregtech.api.items.metaitem.stats.IItemBehaviour;
import gregtech.api.items.metaitem.stats.IItemCapabilityProvider;
import gregtech.api.util.TextFormattingUtil;

import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;

public class AntimatterCellBehavior implements IItemBehaviour, IItemCapabilityProvider {

    public static final int MAX_ANTIMATTER_MB = 1000;
    public static final long MAX_CHARGE_EU = 1_000_000_000L; // 1B EU
    public static final long DRAIN_PER_TICK = 10_000L;        // 10k EU/t
    public static final String ANTIMATTER_KEY = "AntimatterAmount";

    public static int getAntimatterAmount(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTagCompound()) return 0;
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null ? tag.getInteger(ANTIMATTER_KEY) : 0;
    }

    public static void setAntimatterAmount(ItemStack stack, int amount) {
        if (stack.isEmpty()) return;
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        int clamped = Math.max(0, Math.min(MAX_ANTIMATTER_MB, amount));
        tag.setInteger(ANTIMATTER_KEY, clamped);
    }

    public static boolean isSafelyCharged(ItemStack stack) {
        IElectricItem electric = stack.getCapability(GregtechCapabilities.CAPABILITY_ELECTRIC_ITEM, null);
        return electric != null && electric.getCharge() > DRAIN_PER_TICK * 20L;
    }

    public boolean onEntityItemUpdate(net.minecraft.entity.item.EntityItem entityItem) {
        World world = entityItem.world;
        if (world == null || world.isRemote) return false;

        ItemStack stack = entityItem.getItem();
        if (tickDischarge(world, stack, 1, entityItem.posX, entityItem.posY + 0.25, entityItem.posZ, null)) {
            entityItem.setDead();
        }
        return false;
    }

    public static boolean tickDischarge(World world, ItemStack stack, int ticksElapsed,
                                        double x, double y, double z, @Nullable Entity holder) {
        if (stack.isEmpty() || !VTMetaItems.ANTIMATTER_CONTAINMENT_CELL.isItemEqual(stack)) return false;

        int antimatter = getAntimatterAmount(stack);
        if (antimatter <= 0) return false;

        IElectricItem electric = stack.getCapability(GregtechCapabilities.CAPABILITY_ELECTRIC_ITEM, null);
        if (electric == null) return false;

        long totalDrain = DRAIN_PER_TICK * ticksElapsed;
        long discharged = electric.discharge(totalDrain, GTValues.UHV, true, false, false);
        if (totalDrain > discharged) {
            stack.setCount(0);
            float explosionPower = 4.0F + (antimatter / 1000.0F) * 21.0F;
            if (holder != null) {
                holder.attackEntityFrom(DamageSource.OUT_OF_WORLD, 1000.0F);
            }
            world.createExplosion(null, x, y, z, explosionPower, true);
            return true;
        }
        return false;
    }

    @Override
    public ICapabilityProvider createProvider(ItemStack stack) {
        return new AntimatterFluidCapability(stack);
    }

    @Override
    public void onUpdate(ItemStack itemStack, Entity entity) {
        World world = entity.world;
        if (world == null || world.isRemote) return;

        int antimatter = getAntimatterAmount(itemStack);
        if (antimatter == 0) return;

        IElectricItem electric = itemStack.getCapability(GregtechCapabilities.CAPABILITY_ELECTRIC_ITEM, null);
        if (electric == null) return;

        long discharged = electric.discharge(DRAIN_PER_TICK, GTValues.UHV, true, false, false);
        if (DRAIN_PER_TICK > discharged) {
            itemStack.setCount(0);
            if (entity instanceof EntityPlayer) {
                ((EntityPlayer) entity).inventory.markDirty();
            }
            float explosionPower = 4.0F + (antimatter / 1000.0F) * 21.0F;
            entity.attackEntityFrom(DamageSource.OUT_OF_WORLD, 1000.0F);
            world.createExplosion(null, entity.posX, entity.posY + 0.5, entity.posZ, explosionPower, true);
        }
    }

    @Override
    public void addInformation(ItemStack itemStack, List<String> lines) {
        int amount = getAntimatterAmount(itemStack);
        if (amount > 0) {
            lines.add(TextFormatting.LIGHT_PURPLE + I18n.format("gtvoidtech.item.antimatter_cell.stored",
                    TextFormattingUtil.formatNumbers(amount),
                    TextFormattingUtil.formatNumbers(MAX_ANTIMATTER_MB)));
            lines.add(TextFormatting.RED + I18n.format("gtvoidtech.item.antimatter_cell.drain",
                    TextFormattingUtil.formatNumbers(DRAIN_PER_TICK)));
        } else {
            lines.add(TextFormatting.GRAY + I18n.format("gtvoidtech.item.antimatter_cell.empty"));
        }
        lines.add(TextFormatting.DARK_RED + I18n.format("gtvoidtech.item.antimatter_cell.warning"));
    }

    private static class AntimatterFluidCapability implements ICapabilityProvider, IFluidHandlerItem {

        private final ItemStack container;

        public AntimatterFluidCapability(ItemStack container) {
            this.container = container;
        }

        @Override
        public boolean hasCapability(@NotNull Capability<?> capability, @Nullable EnumFacing facing) {
            return capability == CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY;
        }

        @Nullable
        @Override
        @SuppressWarnings("unchecked")
        public <T> T getCapability(@NotNull Capability<T> capability, @Nullable EnumFacing facing) {
            return capability == CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY ? (T) this : null;
        }

        @NotNull
        @Override
        public ItemStack getContainer() {
            return container;
        }

        @Override
        public IFluidTankProperties[] getTankProperties() {
            int stored = getAntimatterAmount(container);
            FluidStack contents = (stored > 0 && VTMaterials.Antimatter != null) ?
                    VTMaterials.Antimatter.getPlasma(stored) : null;
            return new IFluidTankProperties[] {
                    new FluidTankProperties(contents, MAX_ANTIMATTER_MB, true, true)
            };
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            if (resource == null || resource.amount <= 0 || VTMaterials.Antimatter == null) return 0;
            if (!resource.isFluidEqual(VTMaterials.Antimatter.getPlasma(1))) return 0;

            int current = getAntimatterAmount(container);
            int canFill = Math.min(MAX_ANTIMATTER_MB - current, resource.amount);
            if (canFill > 0 && doFill) {
                setAntimatterAmount(container, current + canFill);
            }
            return canFill;
        }

        @Nullable
        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            if (resource == null || resource.amount <= 0 || VTMaterials.Antimatter == null) return null;
            if (!resource.isFluidEqual(VTMaterials.Antimatter.getPlasma(1))) return null;
            return drain(resource.amount, doDrain);
        }

        @Nullable
        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) {
            if (maxDrain <= 0 || VTMaterials.Antimatter == null) return null;
            int current = getAntimatterAmount(container);
            int toDrain = Math.min(current, maxDrain);
            if (toDrain <= 0) return null;

            if (doDrain) {
                setAntimatterAmount(container, current - toDrain);
            }
            return VTMaterials.Antimatter.getPlasma(toDrain);
        }
    }
}
