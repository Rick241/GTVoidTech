package ricky.ceu.gtvoidtech.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraftforge.fluids.IFluidTank;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import gregtech.api.metatileentity.multiblock.IMultiblockPart;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;
import gregtech.api.pattern.PatternMatchContext;

import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEPatternHatch;

@Mixin(value = MultiblockControllerBase.class, remap = false)
public abstract class MixinMultiblockControllerAbilities {

    @Shadow
    public abstract List<IMultiblockPart> getMultiblockParts();

    @Shadow
    private Map<MultiblockAbility<?>, List<Object>> multiblockAbilities;

    @Inject(method = "formStructure", at = @At("TAIL"))
    private void gtvoidtech$registerPatternHatchFluids(PatternMatchContext context, CallbackInfo ci) {
        for (IMultiblockPart part : getMultiblockParts()) {
            if (part instanceof MTEPatternHatch) {
                MTEPatternHatch hatch = (MTEPatternHatch) part;
                List<Object> fluidInputs = multiblockAbilities.computeIfAbsent(
                        MultiblockAbility.IMPORT_FLUIDS, k -> new ArrayList<>());
                for (IFluidTank tank : hatch.getFluidBuffer().getFluidTanks()) {
                    if (!fluidInputs.contains(tank)) {
                        fluidInputs.add(tank);
                    }
                }
            }
        }
    }
}
