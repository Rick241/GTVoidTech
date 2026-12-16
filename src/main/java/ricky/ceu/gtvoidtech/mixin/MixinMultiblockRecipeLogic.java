package ricky.ceu.gtvoidtech.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import gregtech.api.capability.impl.AbstractRecipeLogic;
import gregtech.api.metatileentity.MTETrait;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;
import gregtech.api.recipes.Recipe;

import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;
import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.QubitProperty;

@Mixin(value = AbstractRecipeLogic.class, remap = false)
public abstract class MixinMultiblockRecipeLogic extends MTETrait {


    public MixinMultiblockRecipeLogic(MetaTileEntity metaTileEntity) {
        super(metaTileEntity);
    }


    @Shadow
    protected Recipe previousRecipe;

    @Shadow
    protected boolean canRecipeProgress;

    @Inject(method = "checkRecipe", at = @At("RETURN"), cancellable = true)
    private void checkQubitRequirement(Recipe recipe, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;
        if (!gtvoidtech$consumeQubits(recipe, true)) {
            cir.setReturnValue(false);

        }
    }

    @Inject(method = "updateRecipeProgress", at = @At("HEAD"), cancellable = true)
    private void consumeQubitsPerTick(CallbackInfo ci) {
        if (this.previousRecipe != null && this.canRecipeProgress) {
            if (!gtvoidtech$consumeQubits(this.previousRecipe, false)) {
                ci.cancel();
            }
        }
    }

    @Unique
    private boolean gtvoidtech$consumeQubits(Recipe recipe, boolean simulate) {
        if (!recipe.hasProperty(QubitProperty.getInstance())) return true;
        int required = recipe.getProperty(QubitProperty.getInstance(), 0);
        if (required <= 0) return true;

        if (!(this.metaTileEntity instanceof MultiblockControllerBase)) return false;
        MultiblockControllerBase controller = (MultiblockControllerBase) this.metaTileEntity;

        List<IQubitContainer> inputs = controller.getAbilities(VTMultiblockAbility.INPUT_QUBIT);
        if (inputs == null || inputs.isEmpty()) return false;

        long available = 0;
        for (IQubitContainer container : inputs) {
            available += container.getQubitStored();
        }
        if (available < required) return false;

        if (!simulate) {
            long remaining = required;
            for (IQubitContainer container : inputs) {
                if (remaining <= 0) break;
                remaining -= container.removeQubit(remaining);
            }
        }
        return true;
    }
}
