package ricky.ceu.gtvoidtech.mixin;

import net.minecraft.inventory.InventoryCrafting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.MetaTileEntityHolder;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.crafting.ICraftingProviderHelper;

/**
 * Makes the MetaTileEntityHolder expose ICraftingProvider when the hosted
 * MetaTileEntity implements it (needed for MTEPatternHatch).
 */
@Mixin(value = MetaTileEntityHolder.class, remap = false)
public abstract class MixinMetaTileEntityHolderCrafting implements ICraftingProvider {

    @Shadow
    public abstract MetaTileEntity getMetaTileEntity();

    @Unique
    private ICraftingProvider gtvoidtech$getProvider() {
        MetaTileEntity mte = getMetaTileEntity();
        return (mte instanceof ICraftingProvider) ? (ICraftingProvider) mte : null;
    }

    @Override
    public void provideCrafting(ICraftingProviderHelper helper) {
        ICraftingProvider provider = gtvoidtech$getProvider();
        if (provider != null) {
            provider.provideCrafting(helper);
        }
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails patternDetails, InventoryCrafting table) {
        ICraftingProvider provider = gtvoidtech$getProvider();
        return provider != null && provider.pushPattern(patternDetails, table);
    }

    @Override
    public boolean isBusy() {
        ICraftingProvider provider = gtvoidtech$getProvider();
        return provider != null && provider.isBusy();
    }
}
