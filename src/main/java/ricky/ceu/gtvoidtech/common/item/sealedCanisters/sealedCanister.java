package ricky.ceu.gtvoidtech.common.item.sealedCanisters;

import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

import gregtech.api.items.metaitem.FilteredFluidStats;
import gregtech.api.items.metaitem.stats.IItemColorProvider;
import gregtech.api.items.metaitem.stats.IItemContainerItemProvider;

import ricky.ceu.gtvoidtech.common.item.VTMetaItem;

public class sealedCanister {

    public static void init(VTMetaItem item) {
        // Окрашивает слой 1 (_overlay) в цвет налитого газа или жидкости
        final IItemColorProvider FLUID_OVERLAY_COLOR = (stack, tintIndex) -> {
            if (tintIndex == 1) {
                FluidStack fluid = FluidUtil.getFluidContained(stack);
                if (fluid != null && fluid.getFluid() != null) {
                    return fluid.getFluid().getColor(fluid);
                }
                return 0x222222; // Тёмное пустое окошко, если баллон пуст
            }
            return 0xFFFFFF;
        };

        SEALED_STEEL_CANISTER = item.addItem(100, "sealed_steel_canister")
                .addComponents(
                        new FilteredFluidStats(4000, 1200, true, true, true, false, true),
                        (IItemContainerItemProvider) stack -> SEALED_STEEL_CANISTER.getStackForm(),
                        FLUID_OVERLAY_COLOR)
                .setMaxStackSize(16);

        SEALED_TUNGSTEN_CELL = item.addItem(101, "sealed_tungsten_canister")
                .addComponents(
                        new FilteredFluidStats(16000, 4500, true, true, true, true, true),
                        (IItemContainerItemProvider) stack -> SEALED_TUNGSTEN_CELL.getStackForm(),
                        FLUID_OVERLAY_COLOR)
                .setMaxStackSize(16);

        SEALED_VDA_CAPSULE = item.addItem(102, "sealed_vda_canister")
                .addComponents(
                        new FilteredFluidStats(64000, 100000, true, true, true, true, true),
                        (IItemContainerItemProvider) stack -> SEALED_VDA_CAPSULE.getStackForm(),
                        FLUID_OVERLAY_COLOR)
                .setMaxStackSize(16);
    }
}
