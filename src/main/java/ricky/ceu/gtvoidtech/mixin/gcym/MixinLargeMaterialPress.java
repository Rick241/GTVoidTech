package ricky.ceu.gtvoidtech.mixin.gcym;

import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.PatternMatchContext;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.recipeproperties.IRecipePropertyStorage;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.MetaBlocks;

import gregicality.multiblocks.api.capability.impl.GCYMMultiblockRecipeLogic;
import gregicality.multiblocks.api.metatileentity.GCYMRecipeMapMultiblockController;
import gregicality.multiblocks.common.block.GCYMMetaBlocks;
import gregicality.multiblocks.common.block.blocks.BlockLargeMultiblockCasing;
import gregicality.multiblocks.common.metatileentities.multiblock.standard.MetaTileEntityLargeBender;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;
import ricky.ceu.gtvoidtech.api.util.VTComponentHelper;

@Mixin(value = MetaTileEntityLargeBender.class, remap = false)
public abstract class MixinLargeMaterialPress extends GCYMRecipeMapMultiblockController {

    @Unique
    private int vt$pistonTier = 0;

    @Unique
    private int vt$conveyorTier = 0;

    public MixinLargeMaterialPress(ResourceLocation metaTileEntityId, RecipeMap<?>[] recipeMaps) {
        super(metaTileEntityId, recipeMaps);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void vt$onInit(ResourceLocation metaTileEntityId, CallbackInfo ci) {
        this.recipeMapWorkable = new GCYMMultiblockRecipeLogic(this) {

            @Override
            protected void modifyOverclockPost(@NotNull int[] resultOverclock,
                                               @NotNull IRecipePropertyStorage storage) {
                super.modifyOverclockPost(resultOverclock, storage);
                resultOverclock[0] = Math.max(1, (int) Math.round(resultOverclock[0] * vt$getEnergyMultiplier()));
                resultOverclock[1] = Math.max(1, (int) Math.round(resultOverclock[1] * vt$getDurationMultiplier()));
            }
        };
    }

    /**
     * @author RickTechLord
     * @reason GTVoidTech
     */
    @Overwrite
    protected @NotNull BlockPattern createStructurePattern() {
        return FactoryBlockPattern.start()
                .aisle("XXXXXXX", "XXXXXXX", "XXXXXXX")
                .aisle("XXXXXXX", "XXXCPPX", "XXXXXXX")
                .aisle("XXXXXXX", "XSXGGGX", "XXXXXXX")
                .where('S', selfPredicate())
                .where('X', states(getCasingState()).setMinGlobalLimited(40).or(autoAbilities()))
                .where('G', states(MetaBlocks.TRANSPARENT_CASING.getState(BlockGlassCasing.CasingType.TEMPERED_GLASS)))
                .where('C', GTVoidTechTraceabilityPredicate.conveyorCasings())
                .where('P', GTVoidTechTraceabilityPredicate.pistonCasings())
                .build();
    }

    @Override
    protected void formStructure(PatternMatchContext context) {
        super.formStructure(context);
        this.vt$pistonTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.PISTON_TIER_KEY, 0);
        this.vt$conveyorTier = context.getOrDefault(GTVoidTechTraceabilityPredicate.CONVEYOR_TIER_KEY, 0);
    }

    @Override
    public void invalidateStructure() {
        super.invalidateStructure();
        this.vt$pistonTier = 0;
        this.vt$conveyorTier = 0;
    }

    @Unique
    private double vt$getDurationMultiplier() {
        return vt$pistonTier > 0 ? Math.pow(1.08, vt$pistonTier) : 1.0;
    }

    @Unique
    private double vt$getEnergyMultiplier() {
        return vt$conveyorTier > 0 ? Math.pow(1.05, vt$conveyorTier) : 1.0;
    }

    @Override
    public int getMaxParallel() {
        int parallel = super.getMaxParallel();
        int bonusParallel = 0;

        if (vt$pistonTier > 0) bonusParallel += vt$pistonTier * 2;
        if (vt$conveyorTier > 0) bonusParallel += vt$conveyorTier * 2;

        if (bonusParallel > 0) {
            parallel = Math.max(parallel, 1) + bonusParallel;
        }
        return parallel;
    }

    @Override
    public boolean isParallel() {
        return vt$pistonTier > 0 || vt$conveyorTier > 0 || super.isParallel();
    }

    @Override
    protected void addDisplayText(List<ITextComponent> textList) {
        super.addDisplayText(textList);
        if (!isStructureFormed()) return;

        VTComponentHelper.appendComponentText(textList,
                0, vt$pistonTier, 0, vt$conveyorTier, 0, 0, 0, 0,
                vt$getDurationMultiplier(), vt$getEnergyMultiplier());
    }

    private static IBlockState getCasingState() {
        return GCYMMetaBlocks.LARGE_MULTIBLOCK_CASING
                .getState(BlockLargeMultiblockCasing.CasingType.STRESS_PROOF_CASING);
    }
}
