package ricky.ceu.gtvoidtech.common.metatileentities.machines;

import static gregtech.api.util.RelativeDirection.*;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.capability.impl.MultiblockRecipeLogic;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;
import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.RecipeMapMultiblockController;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.Textures;

import java.util.List;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.render.VTTextures;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockGlassCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockUniqueCasings;

public class VTBioReactor extends RecipeMapMultiblockController {

    public VTBioReactor(ResourceLocation metaTileEntityId) {
        super(metaTileEntityId, VTRecipeMaps.BIO_REACTOR_RECIPES);
        this.recipeMapWorkable = new MultiblockRecipeLogic(this, true);
    }

    @Override
    public MetaTileEntity createMetaTileEntity(IGregTechTileEntity tileEntity) {
        return new VTBioReactor(metaTileEntityId);
    }

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start(RIGHT, FRONT, UP)
                .aisle("XXSXX", "XXXXX", "XXXXX", "XXXXX", "XXXXX")
                .aisle("XGGGX", "G#W#G", "GWAWG", "G#W#G", "XGGGX")
                .aisle("XGGGX", "G#Y#G", "GYAYG", "G#Y#G", "XGGGX")
                .aisle("XGGGX", "G#Y#G", "GYAYG", "G#Y#G", "XGGGX")
                .aisle("XXXXX", "XXXXX", "XXXXX", "XXXXX", "XXXXX")
                .where('S', selfPredicate())
                .where('X', states(getCasingState()).setMinGlobalLimited(40)
                        .or(autoAbilities(true, true, true, true, true, true, false)))
                .where('G', states(getGlassState()))
                .where('#', air())
                .where('A', states(getCasingState2()))
                .where('W', states(getCasingState3()))
                .where('Y', states(getCasingState4()))
                .build();
    }



    protected IBlockState getCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                .getState(VTBlockLargeMultiblockCasing.CasingType.BIO_REACTOR_CASING);
    }

    protected IBlockState getCasingState2() {
        return VTMetaBlocks.MOTOR_CASING.getDefaultState();
    }

    protected IBlockState getCasingState3() {
        return VTMetaBlocks.PUMP_CASING.getDefaultState();
    }

    protected IBlockState getCasingState4() {
        return VTMetaBlocks.FIELD_GEN_CASING.getDefaultState();
    }


    protected IBlockState getGlassState() {
        return VTMetaBlocks.VT_GLASS_CASING
                .getState(VTBlockGlassCasing.CasingType.OSMIRIDIUM_REINFORCED_GLASS);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart sourcePart) {
        return VTTextures.BIO_REACTOR;
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected @NotNull ICubeRenderer getFrontOverlay() {
        return Textures.CHEMICAL_REACTOR_OVERLAY;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip, boolean advanced) {
        super.addInformation(stack, world, tooltip, advanced);
        tooltip.add(I18n.format("gtvoidtech.machine.bio_reactor.tooltip.1"));
        tooltip.add(I18n.format("gtvoidtech.machine.bio_reactor.tooltip.2"));
    }
}
