package ricky.ceu.gtvoidtech.common.metatileentities.machines.collapsReactor;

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
import gregtech.common.blocks.BlockFusionCasing;
import gregtech.common.blocks.MetaBlocks;

public final class CollapsarStructure {

    private CollapsarStructure() {}

    public static @NotNull BlockPattern create(@NotNull TraceabilityPredicate selfPredicate, int radius) {
        int size = radius * 2 + 1;
        int center = radius;
        String[][] aisles = new String[size][size];

        for (int z = 0; z < size; z++) {
            for (int y = 0; y < size; y++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < size; x++) {
                    if (z == 0 && y == center && x == center) {
                        row.append('S');
                        continue;
                    }
                    boolean isLeftHatch = (x == 0 && y == center && z == center);
                    boolean isRightHatch = (x == size - 1 && y == center && z == center);
                    boolean isBackHatch = (x == center && y == center && z == size - 1);
                    if (isLeftHatch || isRightHatch || isBackHatch) {
                        row.append('F');
                        continue;
                    }
                    double dist = Math.sqrt(
                            Math.pow(x - center, 2) +
                                    Math.pow(y - center, 2) +
                                    Math.pow(z - center, 2));
                    if (radius + 0.35 >= dist && dist >= radius - 1.65) {
                        boolean isMainRib = (x == center || z == center);
                        boolean isEquatorialWindow = 2 >= Math.abs(y - center) && !isMainRib;
                        boolean isPolarWindow = Math.abs(y - center) >= radius - 2 &&
                                4.5 >= Math.hypot(x - center, z - center);
                        if (isEquatorialWindow || isPolarWindow) {
                            row.append('G');
                        } else if (dist > radius - 0.8) {
                            row.append('C');
                        } else {
                            row.append('K');
                        }
                    } else {
                        row.append(' ');
                    }
                }
                aisles[z][y] = row.toString();
            }
        }

        FactoryBlockPattern pattern = FactoryBlockPattern.start(
                RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.FRONT);
        for (String[] aisle : aisles) {
            pattern.aisle(aisle);
        }

        return pattern
                .where('S', selfPredicate)
                .where('F', abilities(MultiblockAbility.IMPORT_FLUIDS, MultiblockAbility.EXPORT_FLUIDS))
                .where('C', states(getCasingState())
                        .or(abilities(MultiblockAbility.INPUT_ENERGY).setMaxGlobalLimited(2).setMinGlobalLimited(1)))
                .where('K', states(getCoilState()))
                .where('G', states(getGlassState()))
                .where(' ', any())
                .build();
    }

    public static void destroySphere(World world, BlockPos center, BlockPos controllerPos, int radius) {
        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();
        for (int dx = -radius - 1; radius + 1 >= dx; dx++) {
            for (int dy = -radius - 1; radius + 1 >= dy; dy++) {
                for (int dz = -radius - 1; radius + 1 >= dz; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (radius + 1.5 >= dist && dist >= radius - 2.5) {
                        mutPos.setPos(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                        if (!world.isBlockLoaded(mutPos)) continue;   // взрыв не подгружает чанки
                        if (!world.isAirBlock(mutPos)) {
                            world.setBlockState(mutPos, Blocks.AIR.getDefaultState(), 2);
                        }
                    }
                }
            }
        }
        world.setBlockState(controllerPos, Blocks.AIR.getDefaultState(), 3);
    }

    private static IBlockState getCasingState() {
        return MetaBlocks.FUSION_CASING.getState(BlockFusionCasing.CasingType.FUSION_CASING_MK3);
    }

    private static IBlockState getCoilState() {
        return MetaBlocks.FUSION_CASING.getState(BlockFusionCasing.CasingType.FUSION_COIL);
    }

    private static IBlockState getGlassState() {
        return MetaBlocks.TRANSPARENT_CASING.getDefaultState();
    }
}
