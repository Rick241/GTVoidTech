package ricky.ceu.gtvoidtech.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.common.metatileentities.multi.electric.MetaTileEntityAssemblyLine;

import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;

@Mixin(value = MetaTileEntityAssemblyLine.class, remap = false)
public abstract class MixinMetaTileEntityAssemblyLine extends MultiblockControllerBase {

    public MixinMetaTileEntityAssemblyLine(net.minecraft.util.ResourceLocation metaTileEntityId) {
        super(metaTileEntityId);
    }

    @ModifyArg(
            method = "createStructurePattern",
            at = @At(
                    value = "INVOKE",
                    target = "Lgregtech/api/pattern/FactoryBlockPattern;where(CLgregtech/api/pattern/TraceabilityPredicate;)Lgregtech/api/pattern/FactoryBlockPattern;"
            ),
            index = 1
    )
    private TraceabilityPredicate allowQubitInputHatch(char symbol, TraceabilityPredicate predicate) {
        if (symbol == 'F') {
            return predicate.or(abilities(VTMultiblockAbility.INPUT_QUBIT).setMaxGlobalLimited(2));
        }
        return predicate;
    }
}
