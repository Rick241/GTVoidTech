package ricky.ceu.gtvoidtech.common.metatileentities.machines.Steam;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;

import gregtech.api.capability.impl.SteamMultiWorkable;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.RecipeMapSteamMultiblockController;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.material.Materials;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;
import gregtech.common.blocks.*;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;

import static ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate.vt_abilities;

public class VTLargeAdvancedBronzeSteamOven extends RecipeMapSteamMultiblockController {

    private static final int MaxParallel = VTConfigHolder.steamMachines.maxLargeAdvSteamOvenParallel;

    public VTLargeAdvancedBronzeSteamOven(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, RecipeMaps.FURNACE_RECIPES, CONVERSION_RATE);
        this.recipeMapWorkable = new SteamMultiWorkable(this, CONVERSION_RATE);
        this.recipeMapWorkable.setParallelLimit(MaxParallel);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity iGregTechTileEntity) {
        return new VTLargeAdvancedBronzeSteamOven(metaTileEntityId);
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                .aisle("BBBBB", "F###F", "F###F", "F###F", "F###F", "F###F", "CCCCC", "#####")
                .aisle("BBBBB", "#AAA#", "#CPC#", "#CCC#", "#CCC#", "#CCC#", "CCCCC", "#CCC#")
                .aisle("BBBBB", "#AAA#", "#CYC#", "#CYC#", "#CYC#", "#CYC#", "CCYCC", "#CTC#")
                .aisle("BBBBB", "#AAA#", "#ISO#", "#CCC#", "#CCC#", "#CCC#", "CCCCC", "#CCC#")
                .aisle("BBBBB", "F###F", "F###F", "F###F", "F###F", "F###F", "CCCCC", "#####")
                .where('S', selfPredicate())
                .where('B', states(getSteamCasing()))
                .where('#', any())
                .where('A', states(getBronzeHull()))
                .where('F', frames(Materials.Bronze))
                .where('C', states(getBronzeCasing()))
                .where('I', abilities(MultiblockAbility.STEAM_IMPORT_ITEMS).setMaxGlobalLimited(1))
                .where('O', abilities(MultiblockAbility.STEAM_EXPORT_ITEMS).setMaxGlobalLimited(1))
                .where('P', abilities(MultiblockAbility.STEAM).setMaxGlobalLimited(1))
                .where('Y', states(getBronzePipe()))
                .where('T', vt_abilities(GTVoidTechTraceabilityPredicate.BRONZE_MUFFLER_ABILITY).setExactLimit(1))
                .build();
    }

    private static IBlockState getSteamCasing() {
        // return MetaBlocks.METAL_CASING.getState(BlockMetalCasing.MetalCasingType.BRONZE_BRICKS);
        return MetaBlocks.STEAM_CASING.getState(BlockSteamCasing.SteamCasingType.BRONZE_BRICKS_HULL);
    }

    private static IBlockState getBronzeHull() {
        return MetaBlocks.BOILER_FIREBOX_CASING.getState(BlockFireboxCasing.FireboxCasingType.BRONZE_FIREBOX);
    }

    private static IBlockState getBronzeCasing() {
        return MetaBlocks.METAL_CASING.getState(BlockMetalCasing.MetalCasingType.BRONZE_BRICKS);
    }

    private static IBlockState getBronzePipe() {
        return MetaBlocks.BOILER_CASING.getState(BlockBoilerCasing.BoilerCasingType.BRONZE_PIPE);
    }

    @Override
    public boolean hasMaintenanceMechanics() {
        return false;
    }

    @Override
    public int getItemOutputLimit() {
        return 1;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return Textures.BRONZE_PLATED_BRICKS;
    }

    @SideOnly(Side.CLIENT)
    @NotNull
    @Override
    protected ICubeRenderer getFrontOverlay() {
        return Textures.ELECTRIC_FURNACE_OVERLAY;
    }

    @Override
    public boolean hasMufflerMechanics() {
        return true;
    }
}
