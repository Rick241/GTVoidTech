package ricky.ceu.gtvoidtech.common.metatileentities.machines.voidCollector;

import static gregtech.api.GTValues.UV;
import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.*;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import org.jetbrains.annotations.NotNull;

import gregtech.api.GTValues;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.MultiblockShapeInfo;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.api.unification.material.Materials;
import gregtech.common.blocks.BlockBoilerCasing;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.MetaBlocks;
import gregtech.common.metatileentities.MetaTileEntities;

import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.BlockRotatableTierCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidFilterBlock;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEVoidRiftScanner;

public final class VoidCollectorStructure {

    private VoidCollectorStructure() {}

    public static @NotNull BlockPattern create(@NotNull TraceabilityPredicate selfPredicate) {
        TraceabilityPredicate hatches = metaTileEntities(MetaTileEntities.ENERGY_INPUT_HATCH)
                .setMinGlobalLimited(1).setMaxGlobalLimited(3).setPreviewCount(1)
                .or(abilities(MultiblockAbility.MAINTENANCE_HATCH).setExactLimit(1).setPreviewCount(1))
                .or(abilities(MultiblockAbility.IMPORT_FLUIDS).setExactLimit(1).setPreviewCount(1))
                .or(abilities(MultiblockAbility.EXPORT_FLUIDS).setExactLimit(1).setPreviewCount(1));

        return FactoryBlockPattern.start()
                .aisle("FNNNNNNNNF", "FNCCCNGGGF", "FNCCCNGGGF", "FNVVVNGGGF", "FNNNNNNNNF", "N  N N N N")
                .aisle("NCCCCNCCCN", "N    C   G", "N    C   G", "NCMMMC   G", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "W    CT  G", "W    CM  G", "VBBBBCBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCRCNCCCN", "W  C CT  G", "W  CCPP  G", "VBBBBBBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "W    CT  G", "W    CM  G", "VBBBBCBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "N    C   G", "N    C   G", "NCMMMC   G", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("FNNNNNNNNF", "FNCSCNGGGF", "FNCCCNGGGF", "FNVVVNGGGF", "FNNNNNNNNF", "N  N N N N")
                .where('S', selfPredicate)
                .where('C', states(getTritaniumCasingState()).setMinGlobalLimited(45).or(hatches))
                .where('N', states(getTriniumCasingState()))
                .where('F', frames(Materials.Trinium))
                .where('T', frames(Materials.Tritanium))
                .where('G', states(getGlassState()))
                .where('V', states(VoidCollectorHandler.getVentCasingState(false),
                        VoidCollectorHandler.getVentCasingState(true)).setExactLimit(12))
                .where('W', abilities(MTEVoidFilterBlock.VOID_FILTER_ABILITY).setExactLimit(6))
                .where('R', abilities(MTEVoidRiftScanner.VOID_RIFT_SCANNER_ABILITY).setExactLimit(1))
                .where('M', states(getAllMotorCasingStates()))
                .where('P', states(getAllPumpCasingStates()))
                .where('B', states(getTungstensteelPipeState()))
                .where('#', air())
                .where(' ', any())
                .build();
    }

    public static void orientFilters(BlockPos controllerPos, EnumFacing controllerFront, List<MTEVoidFilterBlock> filters) {
        for (MTEVoidFilterBlock filter : filters) {
            EnumFacing outward = getOutwardFacing(controllerPos, filter.getPos(), controllerFront);
            if (filter.getFrontFacing() != outward) {
                filter.setFrontFacing(outward);
            }
        }
    }

    private static EnumFacing getOutwardFacing(BlockPos controller, BlockPos filterPos, EnumFacing controllerFront) {
        int dx = filterPos.getX() - controller.getX();
        int dz = filterPos.getZ() - controller.getZ();

        switch (controllerFront) {
            case NORTH:
                if (dx < 0) return EnumFacing.WEST;
                if (dx > 0) return EnumFacing.EAST;
                return dz < 0 ? EnumFacing.NORTH : EnumFacing.SOUTH;
            case SOUTH:
                if (dx < 0) return EnumFacing.EAST;
                if (dx > 0) return EnumFacing.WEST;
                return dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
            case WEST:
                if (dz < 0) return EnumFacing.NORTH;
                if (dz > 0) return EnumFacing.SOUTH;
                return dx < 0 ? EnumFacing.WEST : EnumFacing.EAST;
            case EAST:
                if (dz < 0) return EnumFacing.SOUTH;
                if (dz > 0) return EnumFacing.NORTH;
                return dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
            default:
                return controllerFront.getOpposite();
        }
    }

    public static List<MultiblockShapeInfo> buildMatchingShapes() {
        ArrayList<MultiblockShapeInfo> shapes = new ArrayList<>();

        IBlockState triniumFrame = MetaBlocks.FRAMES.get(Materials.Trinium) != null
                ? MetaBlocks.FRAMES.get(Materials.Trinium).getBlock(Materials.Trinium)
                : Blocks.AIR.getDefaultState();
        IBlockState tritaniumFrame = MetaBlocks.FRAMES.get(Materials.Tritanium) != null
                ? MetaBlocks.FRAMES.get(Materials.Tritanium).getBlock(Materials.Tritanium)
                : Blocks.AIR.getDefaultState();

        shapes.add(MultiblockShapeInfo.builder()
                .aisle("FNNNNNNNNF", "FNCCCNGGGF", "FNCCCNGGGF", "FNVVVNGGGF", "FNNNNNNNNF", "N  N N N N")
                .aisle("NCCCCNCCCN", "N    C   G", "N    C   G", "NCMMMC   G", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "W    CT  G", "W    CM  G", "VBBBBCBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCRCNCCCN", "W  C CT  G", "W  CCPP  G", "VBBBBBBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "W    CT  G", "W    CM  G", "VBBBBCBBBV", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("NCCCCNCCCN", "N    C   G", "N    C   G", "NCMMMC   G", "NCCCCNCCCN", "NNNNNNNNNN")
                .aisle("FNNNNNNNNF", "FNISONGGGF", "FNEHCNGGGF", "FNVVVNGGGF", "FNNNNNNNNF", "N  N N N N")
                .where('S', VTMetaTileEntities.VOID_DUST_COLLECTOR, EnumFacing.SOUTH)
                .where('I', MetaTileEntities.FLUID_IMPORT_HATCH[UV], EnumFacing.SOUTH)
                .where('O', MetaTileEntities.FLUID_EXPORT_HATCH[UV], EnumFacing.SOUTH)
                .where('C', getTritaniumCasingState())
                .where('N', getTriniumCasingState())
                .where('F', triniumFrame)
                .where('T', tritaniumFrame)
                .where('G', getGlassState())
                .where('V', VoidCollectorHandler.getVentCasingState(false))
                .where('W', VTMetaTileEntities.VOID_FILTER_BLOCK, EnumFacing.WEST)
                .where('R', VTMetaTileEntities.VOID_RIFT_SCANNER, EnumFacing.DOWN)
                .where('M', VTMetaBlocks.MOTOR_CASING.getState(BlockRotatableTierCasing.CasingTier.LV))
                .where('P', VTMetaBlocks.PUMP_CASING.getState(BlockRotatableTierCasing.CasingTier.LV))
                .where('B', getTungstensteelPipeState())
                .where(' ', Blocks.AIR.getDefaultState())
                .where('E', MetaTileEntities.ENERGY_INPUT_HATCH[UV], EnumFacing.SOUTH)
                .where('H', MetaTileEntities.MAINTENANCE_HATCH, EnumFacing.SOUTH)
                .build());
        return shapes;
    }

    private static IBlockState getTritaniumCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(VTBlockLargeMultiblockCasing.CasingType.TRITANIUM_CASING);
    }

    private static IBlockState getTriniumCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(VTBlockLargeMultiblockCasing.CasingType.TRINIUM_CASING);
    }

    private static IBlockState getTungstensteelPipeState() {
        return MetaBlocks.BOILER_CASING.getState(BlockBoilerCasing.BoilerCasingType.TUNGSTENSTEEL_PIPE);
    }

    private static IBlockState getGlassState() {
        return MetaBlocks.TRANSPARENT_CASING.getState(BlockGlassCasing.CasingType.LAMINATED_GLASS);
    }

    private static IBlockState[] getAllMotorCasingStates() {
        BlockRotatableTierCasing.CasingTier[] tiers = BlockRotatableTierCasing.CasingTier.values();
        IBlockState[] result = new IBlockState[tiers.length];
        for (int i = 0; i < tiers.length; i++) {
            result[i] = VTMetaBlocks.MOTOR_CASING.getState(tiers[i]);
        }
        return result;
    }

    private static IBlockState[] getAllPumpCasingStates() {
        BlockRotatableTierCasing.CasingTier[] tiers = BlockRotatableTierCasing.CasingTier.values();
        IBlockState[] result = new IBlockState[tiers.length];
        for (int i = 0; i < tiers.length; i++) {
            result[i] = VTMetaBlocks.PUMP_CASING.getState(tiers[i]);
        }
        return result;
    }
}
