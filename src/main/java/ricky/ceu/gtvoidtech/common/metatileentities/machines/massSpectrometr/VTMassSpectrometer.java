package ricky.ceu.gtvoidtech.common.metatileentities.machines.massSpectrometr;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.capability.IOpticalComputationHatch;
import gregtech.api.capability.IOpticalComputationProvider;
import gregtech.api.capability.IOpticalComputationReceiver;
import gregtech.api.capability.impl.ComputationRecipeLogic;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.MultiblockShapeInfo;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.render.VTTextures;

public class VTMassSpectrometer extends RecipeMapMultiblockController
                                implements IOpticalComputationReceiver {

    private IOpticalComputationProvider computationProvider;

    public VTMassSpectrometer(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.MASS_SPECTROMETER_RECIPES);
        this.recipeMapWorkable = new ComputationRecipeLogic(this, ComputationRecipeLogic.ComputationType.STEADY);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTMassSpectrometer(metaTileEntityId);
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        List<IOpticalComputationHatch> providers = getAbilities(MultiblockAbility.COMPUTATION_DATA_RECEPTION);
        if (!providers.isEmpty()) {
            this.computationProvider = providers.get(0);
        }
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.computationProvider = null;
    }

    @Override
    public IOpticalComputationProvider getComputationProvider() {
        return this.computationProvider;
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return MassSpectrometerStructure.create(selfPredicate());
    }

    @Override
    public List<MultiblockShapeInfo> getMatchingShapes() {
        return MassSpectrometerStructure.buildMatchingShapes();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return VTTextures.SPECTROMETER_CASING;
    }

    @SideOnly(Side.CLIENT)
    @NotNull
    @Override
    protected ICubeRenderer getFrontOverlay() {
        return Textures.DATA_BANK_OVERLAY;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.mass_spectrometer.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.mass_spectrometer.tooltip.2"));
        tooltip.add(I18n.format("gtvoidtech.machine.mass_spectrometer.tooltip.3"));
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        int availableCWUt = computationProvider != null ? computationProvider.getMaxCWUt() : 0;
        int currentCWUt = 0;
        if (this.recipeMapWorkable instanceof ComputationRecipeLogic) {
            currentCWUt = ((ComputationRecipeLogic) this.recipeMapWorkable).getCurrentDrawnCWUt();
        }

        textList.add(new TextComponentTranslation(
                "gtvoidtech.gui.mass_spectrometer.cwut",
                TextFormatting.AQUA.toString() + currentCWUt + TextFormatting.GRAY,
                TextFormatting.GREEN.toString() + availableCWUt));

        if (this.recipeMapWorkable.isWorkingEnabled() && !this.recipeMapWorkable.isActive() && availableCWUt == 0) {
            textList.add(new TextComponentTranslation("gtvoidtech.gui.mass_spectrometer.no_computation")
                    .setStyle(new Style().setColor(TextFormatting.RED)));
        }
    }
}
