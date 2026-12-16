package ricky.ceu.gtvoidtech.mixin;

import java.util.List;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import gregtech.api.capability.impl.AbstractRecipeLogic;
import gregtech.api.metatileentity.multiblock.MultiblockWithDisplayBase;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.api.recipes.Recipe;

import ricky.ceu.gtvoidtech.api.capability.IQubitContainer;
import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.QubitProperty;

@Mixin(value = RecipeMapMultiblockController.class, remap = false)
public abstract class MixinRecipeMapMultiblockController extends MultiblockWithDisplayBase {

    @Shadow
    protected gregtech.api.capability.impl.MultiblockRecipeLogic recipeMapWorkable;


    public MixinRecipeMapMultiblockController(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId);
    }

    @Inject(method = "addDisplayText", at = @At("RETURN"))
    private void addQubitDisplayText(List<ITextComponent> textList, CallbackInfo ci) {
        if (!isStructureFormed()) return;

        List<IQubitContainer> inputs = getAbilities(VTMultiblockAbility.INPUT_QUBIT);
        if (inputs == null || inputs.isEmpty()) return;

        long stored = 0;
        long capacity = 0;
        for (IQubitContainer container : inputs) {
            stored += container.getQubitStored();
            capacity += container.getQubitCapacity();
        }

        textList.add(new TextComponentTranslation("gtvoidtech.machine.qubit_buffer", stored, capacity)
                .setStyle(new Style().setColor(TextFormatting.LIGHT_PURPLE)));

        if (recipeMapWorkable != null && recipeMapWorkable.isActive()) {
            Recipe currentRecipe = recipeMapWorkable.getPreviousRecipe();
            if (currentRecipe != null && currentRecipe.hasProperty(QubitProperty.getInstance())) {
                int usage = currentRecipe.getProperty(QubitProperty.getInstance(), 0);
                if (usage > 0) {
                    textList.add(new TextComponentTranslation("gtvoidtech.machine.qubit_usage", usage)
                            .setStyle(new Style().setColor(TextFormatting.AQUA)));
                }
            }
        }
    }
}
