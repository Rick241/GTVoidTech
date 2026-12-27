package ricky.ceu.gtvoidtech.common.metatileentities.machines.bioReactor;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.*;
import static gregtech.api.util.RelativeDirection.*;

import net.minecraft.block.state.IBlockState;

import org.jetbrains.annotations.NotNull;

import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.TraceabilityPredicate;

import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockGlassCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;

public final class BioReactorStructure {

    private BioReactorStructure() {}

    public static @NotNull BlockPattern create(@NotNull VTBioReactor controller,
                                               @NotNull TraceabilityPredicate selfPredicate) {
        return FactoryBlockPattern.start(RIGHT, FRONT, UP)
                .aisle("XXSXX", "XXXXX", "XXXXX", "XXXXX", "XXXXX")
                .aisle("XGGGX", "G#W#G", "GWAWG", "G#W#G", "XGGGX")
                .aisle("XGGGX", "G#Y#G", "GYAYG", "G#Y#G", "XGGGX")
                .aisle("XGGGX", "G#Y#G", "GYAYG", "G#Y#G", "XGGGX")
                .aisle("XXXXX", "XXXXX", "XXXXX", "XXXXX", "XXXXX")
                .where('S', selfPredicate)
                .where('X', states(getCasingState()).setMinGlobalLimited(40)
                        .or(controller.autoAbilities(true, true, true, true, true, true, false)))
                .where('G', states(getGlassState()))
                .where('#', air())
                .where('A', states(getMotorCasingState()))
                .where('W', states(getPumpCasingState()))
                .where('Y', states(getFieldGenCasingState()))
                .build();
    }

    public static IBlockState getCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                .getState(VTBlockLargeMultiblockCasing.CasingType.BIO_REACTOR_CASING);
    }

    public static IBlockState getMotorCasingState() {
        return VTMetaBlocks.MOTOR_CASING.getDefaultState();
    }

    public static IBlockState getPumpCasingState() {
        return VTMetaBlocks.PUMP_CASING.getDefaultState();
    }

    public static IBlockState getFieldGenCasingState() {
        return VTMetaBlocks.FIELD_GEN_CASING.getDefaultState();
    }

    public static IBlockState getGlassState() {
        return VTMetaBlocks.VT_GLASS_CASING
                .getState(VTBlockGlassCasing.CasingType.OSMIRIDIUM_REINFORCED_GLASS);
    }
}
