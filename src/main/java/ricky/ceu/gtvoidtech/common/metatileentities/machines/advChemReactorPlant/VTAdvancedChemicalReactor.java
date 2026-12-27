package ricky.ceu.gtvoidtech.common.metatileentities.machines.advChemReactorPlant;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import org.jetbrains.annotations.NotNull;

import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.RecipeMaps;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.core.sound.GTSoundEvents;

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;

public class VTAdvancedChemicalReactor extends VTMultiblockController {

    public VTAdvancedChemicalReactor(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId,
                RecipeMaps.LARGE_CHEMICAL_RECIPES,
                VTRecipeMaps.CHEMICAL_PLANT_RECIPES);
        this.recipeMapWorkable = new AdvChemReactorWorkableHandler(this);
    }

    @Override
    public @NotNull MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTAdvancedChemicalReactor(metaTileEntityId);
    }

    @Override
    protected BlockPattern createStructurePattern() {
        return AdvChemReactorStructure.create(this, selfPredicate());
    }

    @Override
    public boolean isTiered() {
        return true;
    }

    @Override
    public boolean canBeDistinct() {
        return true;
    }

    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.INERT_PTFE_CASING;
    }

    @Override
    public SoundEvent getBreakdownSound() {
        return GTSoundEvents.BREAKDOWN_ELECTRICAL;
    }

    @Override
    public void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (isStructureFormed()) {
            RecipeMap<?> activeMap = getRecipeMap();
            String modeName = (activeMap == VTRecipeMaps.CHEMICAL_PLANT_RECIPES) ?
                    I18n.format("gtvoidtech.machine.advanced_chemical_reactor.plant") :
                    I18n.format("gtvoidtech.machine.advanced_chemical_reactor.large");

            ITextComponent modeLine = new TextComponentString(TextFormatting.WHITE + modeName);
            if (!textList.isEmpty()) {
                textList.set(0, modeLine);
            } else {
                textList.add(modeLine);
            }
        }
    }
}
