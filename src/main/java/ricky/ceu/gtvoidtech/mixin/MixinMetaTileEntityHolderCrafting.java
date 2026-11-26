package ricky.ceu.gtvoidtech.mixin;

import net.minecraft.inventory.InventoryCrafting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.MetaTileEntityHolder;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.crafting.ICraftingProviderHelper;

/**
 * AE2 checks ICraftingProvider on the grid host (holder), not the MTE.
 * Delegates to MTE when it implements ICraftingProvider (MTEPatternHatch).
 */
@Mixin(value = MetaTileEntityHolder.class, remap = false)
public abstract class MixinMetaTileEntityHolderCrafting implements ICraftingProvider {

    @Shadow
    MetaTileEntity metaTileEntity;

    private ICraftingProvider provider() {
        return metaTileEntity instanceof ICraftingProvider ? (ICraftingProvider) metaTileEntity : null;
    }

    @Override
    public void provideCrafting(ICraftingProviderHelper helper) {
        ICraftingProvider p = provider();
        if (p != null) p.provideCrafting(helper);
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails details, InventoryCrafting table) {
        ICraftingProvider p = provider();
        return p != null && p.pushPattern(details, table);
    }

    @Override
    public boolean isBusy() {
        ICraftingProvider p = provider();
        return p != null && p.isBusy();
    }
}
