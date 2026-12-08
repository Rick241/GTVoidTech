package ricky.ceu.gtvoidtech.common.item.behaviors;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;

import gregtech.api.items.metaitem.stats.IItemCapabilityProvider;

public class SealedContainerBehavior implements IItemCapabilityProvider {

    private final int capacity;
    private final int maxHazardTier; // 1 = токсичные, 2 = радиация/сверхтоксичные

    public SealedContainerBehavior(int capacity, int maxHazardTier) {
        this.capacity = capacity;
        this.maxHazardTier = maxHazardTier;
    }

    @Override
    public ICapabilityProvider createProvider(ItemStack stack) {
        return new FluidHandlerItemStack(stack, capacity) {

            @Override
            public boolean canFillFluidType(FluidStack fluid) {
                // Разрешаем заливать любые жидкости/газы, но защищаем игрока от VoidHazardBehavior!
                return fluid != null;
            }
        };
    }

    public int getMaxHazardTier() {
        return maxHazardTier;
    }
}
