package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import static gregtech.api.recipes.logic.OverclockingLogic.*;

import java.util.List;

import net.minecraft.block.state.IBlockState;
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
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.recipes.recipeproperties.IRecipePropertyStorage;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.BlockBoilerCasing;
import gregtech.common.blocks.BlockMetalCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.core.sound.GTSoundEvents;

import ricky.ceu.gtvoidtech.api.metatileentity.VTMultiblockController;
import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;

public class VTAdvancedChemicalReactor extends VTMultiblockController {

    public VTAdvancedChemicalReactor(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId,
                RecipeMaps.LARGE_CHEMICAL_RECIPES,
                VTRecipeMaps.CHEMICAL_PLANT_RECIPES);
        this.recipeMapWorkable = new AdvancedChemicalReactorWorkableHandler(this);
    }

    @Override
    protected BlockPattern createStructurePattern() {
        TraceabilityPredicate casing = states(getCasingState()).setMinGlobalLimited(22);
        TraceabilityPredicate abilities = autoAbilities(true, true, true, true, true, true, false);
        TraceabilityPredicate modules = GTVoidTechTraceabilityPredicate.motorCasings()
                .or(GTVoidTechTraceabilityPredicate.pumpCasings())
                .or(GTVoidTechTraceabilityPredicate.conveyorCasings())
                .or(GTVoidTechTraceabilityPredicate.pistonCasings())
                .or(GTVoidTechTraceabilityPredicate.robotArmCasings())
                .or(GTVoidTechTraceabilityPredicate.emitterCasings())
                .or(GTVoidTechTraceabilityPredicate.sensorCasings())
                .or(GTVoidTechTraceabilityPredicate.fieldGenCasings());

        return FactoryBlockPattern.start()
                .aisle("X   X", "XXXXX", "X   X", "XXXXX", "X   X")
                .aisle("XXXXX", "XCCCX", "XPPPX", "XCCCX", "XXXXX")
                .aisle("X   X", "XPPPX", "XPTPX", "XPPPX", "X   X")
                .aisle("XXXXX", "XCCCX", "XPPPX", "XCCCX", "XXXXX")
                .aisle("X   X", "SXXXX", "X   X", "XXXXX", "X   X")
                .where('S', selfPredicate())
                .where('X', casing.or(abilities))
                .where('T', tieredCasing().or(casing))
                .where('P', states(getPipeCasingState()))
                .where('C', heatingCoils().setMinGlobalLimited(9).setMaxGlobalLimited(12).or(modules))
                .where(' ', any())
                .build();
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

    protected IBlockState getCasingState() {
        return MetaBlocks.METAL_CASING.getState(BlockMetalCasing.MetalCasingType.PTFE_INERT_CASING);
    }

    protected IBlockState getPipeCasingState() {
        return MetaBlocks.BOILER_CASING.getState(BlockBoilerCasing.BoilerCasingType.POLYTETRAFLUOROETHYLENE_PIPE);
    }

    @Override
    public SoundEvent getBreakdownSound() {
        return GTSoundEvents.BREAKDOWN_ELECTRICAL;
    }

    @Override
    public @NotNull MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTAdvancedChemicalReactor(metaTileEntityId);
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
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

    private static class AdvancedChemicalReactorWorkableHandler extends VTMultiblockRecipeLogic {

        public AdvancedChemicalReactorWorkableHandler(VTMultiblockController tileEntity) {
            super(tileEntity);
        }

        @Override
        protected int[] runOverclockingLogic(@NotNull IRecipePropertyStorage propertyStorage, int recipeEUt,
                                             long maxVoltage, int duration, int amountOC) {
            return standardOverclockingLogic(
                    Math.abs(recipeEUt),
                    maxVoltage,
                    duration,
                    amountOC,
                    getOverclockingDurationDivisor(),
                    getOverclockingVoltageMultiplier());
        }

        @Override
        protected double getOverclockingDurationDivisor() {
            return PERFECT_OVERCLOCK_DURATION_DIVISOR;
        }

        @Override
        protected double getOverclockingVoltageMultiplier() {
            return STANDARD_OVERCLOCK_VOLTAGE_MULTIPLIER;
        }
    }
}
