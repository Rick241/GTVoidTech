package ricky.ceu.gtvoidtech.mixin.gcym;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.recipeproperties.IRecipePropertyStorage;
import gregtech.client.renderer.ICubeRenderer;
import gregtech.client.renderer.texture.cube.OrientedOverlayRenderer;

import gregicality.multiblocks.api.capability.impl.GCYMMultiblockRecipeLogic;
import gregicality.multiblocks.api.metatileentity.GCYMRecipeMapMultiblockController;
import gregicality.multiblocks.api.render.GCYMTextures;
import gregicality.multiblocks.common.block.GCYMMetaBlocks;
import gregicality.multiblocks.common.block.blocks.BlockLargeMultiblockCasing;
import gregicality.multiblocks.common.block.blocks.BlockUniqueCasing;
import gregicality.multiblocks.common.metatileentities.multiblock.standard.MetaTileEntityLargeMacerator;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.api.util.VTComponentType;

@Mixin(value = MetaTileEntityLargeMacerator.class, remap = false)
public abstract class MixinLargeMacerator extends GCYMRecipeMapMultiblockController {

    @Unique
    private Map<VTComponentType, Integer> vt$components = Collections.emptyMap();

    public MixinLargeMacerator(ResourceLocation metaTileEntityId, RecipeMap<?>[] recipeMaps) {
        super(metaTileEntityId, recipeMaps);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void vt$onInit(ResourceLocation metaTileEntityId, CallbackInfo ci) {
        this.recipeMapWorkable = new GCYMMultiblockRecipeLogic(this) {

            @Override
            protected void modifyOverclockPost(@NotNull int[] resultOverclock,
                                               @NotNull IRecipePropertyStorage storage) {
                super.modifyOverclockPost(resultOverclock, storage);
                resultOverclock[0] = Math.max(1,
                        (int) Math.round(resultOverclock[0] * VTComponentType.getTotalEnergyMult(vt$components)));
                resultOverclock[1] = Math.max(1,
                        (int) Math.round(resultOverclock[1] * VTComponentType.getTotalDurationMult(vt$components)));
            }
        };
    }

    /**
     * @author GTVoidTech
     * @reason Support motor ComponentCasing
     */

    @Override
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                .aisle("XXXXX", "XXXXX", "XXXXX", "XXXXX")
                .aisle("XXXXX", "XCCCX", "XCCCX", "X###X")
                .aisle("PXXXP", "XCTCX", "XCCCX", "X###X")
                .aisle("XXXXX", "XCCCX", "XCCCX", "X###X")
                .aisle("XXXXX", "XXSXX", "XXXXX", "XXXXX")
                .where('S', selfPredicate())
                .where('X', states(getCasingState()).setMinGlobalLimited(55).or(autoAbilities()))
                .where('C', states(getCasingState2()))
                .where('T', tieredCasing().or(states(getCasingState2())))
                .where('#', air())
                .where('P', GTVoidTechTraceabilityPredicate.motorCasings().or(states(getCasingState())))
                .build();
    }

    private static IBlockState getCasingState() {
        return GCYMMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(BlockLargeMultiblockCasing.CasingType.MACERATOR_CASING);
    }

    private static IBlockState getCasingState2() {
        return GCYMMetaBlocks.UNIQUE_CASING.getState(BlockUniqueCasing.UniqueCasingType.CRUSHING_WHEELS);
    }

    @Override
    public ICubeRenderer getBaseTexture(IMultiblockPart iMultiblockPart) {
        return GCYMTextures.MACERATOR_CASING;
    }

    @Override
    protected @NotNull OrientedOverlayRenderer getFrontOverlay() {
        return GCYMTextures.LARGE_MACERATOR_OVERLAY;
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.vt$components = VTComponentType.readFromContext(context);
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.vt$components = Collections.emptyMap();
    }

    @Override
    public int getMaxParallel() {
        return VTComponentType.calcParallel(super.getMaxParallel(), vt$components);
    }

    @Override
    public boolean isParallel() {
        return VTComponentType.hasParallelBonus(vt$components) || super.isParallel();
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (isStructureFormed()) {
            VTComponentType.appendDisplayText(textList, vt$components);
        }
    }
}
