package ricky.ceu.gtvoidtech.common.metatileentities.machines.advChemReactorPlant;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.*;

import net.minecraft.block.state.IBlockState;

import org.jetbrains.annotations.NotNull;

import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.common.blocks.BlockBoilerCasing;
import gregtech.common.blocks.BlockMetalCasing;
import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.api.util.GTVoidTechTraceabilityPredicate;

public final class AdvChemReactorStructure {

    private AdvChemReactorStructure() {}

    public static @NotNull BlockPattern create(@NotNull VTAdvancedChemicalReactor controller,
                                               @NotNull TraceabilityPredicate selfPredicate) {
        TraceabilityPredicate casing = states(getCasingState()).setMinGlobalLimited(22);
        TraceabilityPredicate abilities = controller.autoAbilities(true, true, true, true, true, true, false);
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
                .where('S', selfPredicate)
                .where('X', casing.or(abilities))
                .where('T', controller.tieredCasing().or(casing))
                .where('P', states(getPipeCasingState()))
                .where('C', heatingCoils().setMinGlobalLimited(9).setMaxGlobalLimited(12).or(modules))
                .where(' ', any())
                .build();
    }

    public static IBlockState getCasingState() {
        return MetaBlocks.METAL_CASING.getState(BlockMetalCasing.MetalCasingType.PTFE_INERT_CASING);
    }

    public static IBlockState getPipeCasingState() {
        return MetaBlocks.BOILER_CASING.getState(BlockBoilerCasing.BoilerCasingType.POLYTETRAFLUOROETHYLENE_PIPE);
    }
}
