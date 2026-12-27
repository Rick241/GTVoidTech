package ricky.ceu.gtvoidtech.common.metatileentities.machines.annihilation;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.*;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import org.jetbrains.annotations.NotNull;

import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.BlockPattern;
import gregtech.api.pattern.FactoryBlockPattern;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.api.util.RelativeDirection;
import gregtech.common.blocks.BlockBoilerCasing;
import gregtech.common.blocks.BlockWireCoil;
import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEAntimatterHatch;

public final class AnnihilationStructure {

    public static final int SIZE = 9;
    public static final int CENTER = 4;

    private AnnihilationStructure() {}

    public static @NotNull BlockPattern create(@NotNull TraceabilityPredicate selfPredicate) {
        String[][] aisles = new String[SIZE][SIZE];

        for (int z = 0; z < SIZE; z++) {
            for (int y = 0; y < SIZE; y++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < SIZE; x++) {
                    // Контроллер S по центру передней грани (z = 0, y = 4, x = 4)
                    if (z == 0 && y == CENTER && x == CENTER) {
                        row.append('S');
                        continue;
                    }

                    boolean isOuterShell = (x == 0 || x == SIZE - 1 || y == 0 || y == SIZE - 1 || z == 0 ||
                            z == SIZE - 1);
                    if (isOuterShell) {
                        row.append('C');
                        continue;
                    }

                    double dist = Math.sqrt(
                            Math.pow(x - CENTER, 2) +
                                    Math.pow(y - CENTER, 2) +
                                    Math.pow(z - CENTER, 2));

                    if (dist <= 2.3) {
                        // Внутренняя полая вакуумная сфера аннигиляции (без стекла!)
                        row.append('#');
                    } else if (dist <= 3.3) {
                        // Слой магнитных катушек вокруг сферы
                        row.append('K');
                    } else {
                        // Слой бланкета и криоканалов между катушками и внешней бронёй
                        row.append('B');
                    }
                }
                aisles[z][y] = row.toString();
            }
        }

        TraceabilityPredicate outerAbilities = states(getArmorCasingState())
                .setMinGlobalLimited(280)
                .or(abilities(MultiblockAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(4))
                .or(abilities(MultiblockAbility.IMPORT_FLUIDS).setMinGlobalLimited(3).setMaxGlobalLimited(4))
                .or(abilities(MultiblockAbility.EXPORT_FLUIDS).setMinGlobalLimited(1).setMaxGlobalLimited(3))
                .or(abilities(MultiblockAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setMaxGlobalLimited(2))
                .or(abilities(MultiblockAbility.MAINTENANCE_HATCH).setExactLimit(1))
                .or(abilities(MTEAntimatterHatch.ANTIMATTER_HATCH_ABILITY).setExactLimit(1));

        FactoryBlockPattern pattern = FactoryBlockPattern.start(
                RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.FRONT);
        for (String[] aisle : aisles) {
            pattern.aisle(aisle);
        }

        return pattern
                .where('S', selfPredicate)
                .where('C', outerAbilities)
                .where('K', states(getCoilState()))
                .where('B', states(getBlanketPipeState()))
                .where('#', air())
                .build();
    }

    public static void destroyCube(World world, BlockPos centerPos, BlockPos controllerPos) {
        BlockPos.MutableBlockPos mut = new BlockPos.MutableBlockPos();
        for (int dx = -CENTER; dx <= CENTER; dx++) {
            for (int dy = -CENTER; dy <= CENTER; dy++) {
                for (int dz = -CENTER; dz <= CENTER; dz++) {
                    mut.setPos(centerPos.getX() + dx, centerPos.getY() + dy, centerPos.getZ() + dz);
                    if (!world.isBlockLoaded(mut)) continue;
                    if (!world.isAirBlock(mut)) {
                        world.setBlockState(mut, Blocks.AIR.getDefaultState(), 2);
                    }
                }
            }
        }
        world.setBlockState(controllerPos, Blocks.AIR.getDefaultState(), 3);
    }

    public static IBlockState getArmorCasingState() {
        return VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(
                VTBlockLargeMultiblockCasing.CasingType.VDA_CASING);
    }

    public static IBlockState getCoilState() {
        return MetaBlocks.WIRE_COIL.getState(BlockWireCoil.CoilType.TRINIUM);
    }

    public static IBlockState getBlanketPipeState() {
        return MetaBlocks.BOILER_CASING.getState(BlockBoilerCasing.BoilerCasingType.TUNGSTENSTEEL_PIPE);
    }
}
