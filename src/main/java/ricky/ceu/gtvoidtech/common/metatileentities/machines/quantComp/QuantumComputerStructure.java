package ricky.ceu.gtvoidtech.common.metatileentities.machines.quantComp;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.*;
import static gregtech.api.util.RelativeDirection.*;

import net.minecraft.block.state.IBlockState;

import org.jetbrains.annotations.NotNull;

import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.common.blocks.BlockComputerCasing;
import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.api.metatileentity.multiblock.VTMultiblockAbility;

public final class QuantumComputerStructure {

    private QuantumComputerStructure() {}

    public static @NotNull BlockPattern create(@NotNull VTQuantumComputer controller,
                                               @NotNull TraceabilityPredicate selfPredicate) {
        return FactoryBlockPattern.start(RIGHT, FRONT, UP)
                .aisle("XSX", "XXX", "XXX")
                .aisle("XXX", "XCX", "XXX")
                .aisle("XXX", "XXX", "XXX")
                .where('S', selfPredicate)
                .where('C', states(getCoreState()))
                .where('X', states(getCasingState()).setMinGlobalLimited(16)
                        .or(controller.autoAbilities(true, true, true, false, false, false, false))
                        .or(abilities(VTMultiblockAbility.OUTPUT_QUBIT).setMinGlobalLimited(1).setMaxGlobalLimited(4)))
                .build();
    }

    public static IBlockState getCasingState() {
        return MetaBlocks.COMPUTER_CASING.getState(BlockComputerCasing.CasingType.COMPUTER_CASING);
    }

    public static IBlockState getCoreState() {
        return MetaBlocks.COMPUTER_CASING.getState(BlockComputerCasing.CasingType.ADVANCED_COMPUTER_CASING);
    }
}
