package ricky.ceu.gtvoidtech.api.util;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.abilities;

import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Supplier;

import net.minecraft.block.state.IBlockState;

import gregtech.api.block.IHeatingCoilBlockStats;
import gregtech.api.capability.IMufflerHatch;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.pattern.PatternStringError;
import gregtech.api.pattern.TraceabilityPredicate;
import gregtech.api.util.BlockInfo;
import gregtech.common.blocks.BlockMetalCasing;
import gregtech.common.blocks.BlockWireCoil;
import gregtech.common.blocks.MetaBlocks;

import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.BlockRotatableTierCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockWireCoil;

@SuppressWarnings("unused")
public final class GTVoidTechTraceabilityPredicate {

    private GTVoidTechTraceabilityPredicate() {}

    public static int coilTemperature = VTBlockWireCoil.CoilType.GRAPHITE_COIL.getTemperature();

    public static final MultiblockAbility<IMufflerHatch> BRONZE_MUFFLER_ABILITY = new MultiblockAbility<>(
            "vt_bronze_muffler");

    public static final MultiblockAbility<IMufflerHatch> STEEL_MUFFLER_ABILITY = new MultiblockAbility<>(
            "vt_steel_muffler");

    // Ключи для чтения тиров внутри контроллера многоблока
    public static final String MOTOR_TIER_KEY = "VTMotorTier";
    public static final String PISTON_TIER_KEY = "VTPistonTier";
    public static final String PUMP_TIER_KEY = "VTPumpTier";
    public static final String CONVEYOR_TIER_KEY = "VTConveyorTier";
    public static final String ROBOT_ARM_TIER_KEY = "VTRobotArmTier";
    public static final String EMITTER_TIER_KEY = "VTEmitterTier";
    public static final String SENSOR_TIER_KEY = "VTSensorTier";
    public static final String FIELD_GEN_TIER_KEY = "VTFieldGenTier";

    @SafeVarargs
    public static TraceabilityPredicate vt_abilities(MultiblockAbility<?>... abilities) {
        return abilities(abilities);
    }

    /**
     * Универсальный предикат в стиле Gregicality Legacy:
     * принимает любой тир блока, проверяет совпадение тиров в структуре и записывает тир в контекст.
     */
    public static TraceabilityPredicate tieredCasing(Supplier<BlockRotatableTierCasing> blockSupplier,
                                                     String contextKey) {
        return new TraceabilityPredicate(blockWorldState -> {
            IBlockState state = blockWorldState.getBlockState();
            BlockRotatableTierCasing targetBlock = blockSupplier.get();

            if (state.getBlock() == targetBlock) {
                BlockRotatableTierCasing.CasingTier tierEnum = targetBlock.getState(state);
                int tier = tierEnum.getTier();

                Object existingTier = blockWorldState.getMatchContext().getOrPut(contextKey, tier);
                if (!existingTier.equals(tier)) {
                    blockWorldState
                            .setError(new PatternStringError("gtvoidtech.multiblock.pattern.error.tiered_casing"));
                    return false;
                }
                return true;
            }
            return false;
        }, () -> Arrays.stream(BlockRotatableTierCasing.CasingTier.values())
                .sorted(Comparator.comparingInt(BlockRotatableTierCasing.CasingTier::getTier))
                .map(tier -> new gregtech.api.util.BlockInfo(blockSupplier.get().getState(tier), null))
                .toArray(gregtech.api.util.BlockInfo[]::new));
    }

    public static TraceabilityPredicate minTempCoils(int minTemperature) {
        IBlockState graphite = VTMetaBlocks.VT_WIRE_COIL.getState(VTBlockWireCoil.CoilType.GRAPHITE_COIL);

        return new TraceabilityPredicate(blockWorldState -> {
            IBlockState state = blockWorldState.getBlockState();
            if (state.equals(graphite) && coilTemperature >= minTemperature) {
                blockWorldState.getMatchContext().set("CoilType", VTBlockWireCoil.CoilType.GRAPHITE_COIL);
                blockWorldState.getMatchContext().getOrCreate("VABlock", java.util.LinkedList::new)
                        .add(blockWorldState.getPos());
                return true;
            }
            if (state.getBlock() instanceof BlockWireCoil) {
                IHeatingCoilBlockStats stats = ((BlockWireCoil) state.getBlock()).getState(state);
                if (stats.getCoilTemperature() >= minTemperature) {
                    blockWorldState.getMatchContext().set("CoilType", stats);
                    blockWorldState.getMatchContext().getOrCreate("VABlock", java.util.LinkedList::new)
                            .add(blockWorldState.getPos());
                    return true;
                }
            }
            return false;
        }, () -> {
            java.util.List<BlockInfo> list = new java.util.ArrayList<>();
            if (coilTemperature >= minTemperature) {
                list.add(new BlockInfo(graphite, null));
            }
            Arrays.stream(BlockWireCoil.CoilType.values())
                    .filter(c -> c.getCoilTemperature() >= minTemperature)
                    .map(c -> new BlockInfo(
                            MetaBlocks.WIRE_COIL.getState(c), null))
                    .forEach(list::add);
            return list.toArray(new gregtech.api.util.BlockInfo[0]);
        });
    }

    // Способность для регистрации люка в многоблоках:
    public static final MultiblockAbility<IFilterHatch> FILTER_HATCH_ABILITY = new MultiblockAbility<>(
            "vt_filter_hatch");

    // Готовый предикат для паттерна многоблока:
    public static TraceabilityPredicate filterHatches() {
        return abilities(FILTER_HATCH_ABILITY);
    }

    // Готовые методы для вставки в BlockPattern многоблоков
    public static TraceabilityPredicate motorCasings() {
        return tieredCasing(() -> VTMetaBlocks.MOTOR_CASING, MOTOR_TIER_KEY);
    }

    public static TraceabilityPredicate pistonCasings() {
        return tieredCasing(() -> VTMetaBlocks.PISTON_CASING, PISTON_TIER_KEY);
    }

    public static TraceabilityPredicate pumpCasings() {
        return tieredCasing(() -> VTMetaBlocks.PUMP_CASING, PUMP_TIER_KEY);
    }

    public static TraceabilityPredicate conveyorCasings() {
        return tieredCasing(() -> VTMetaBlocks.CONVEYOR_CASING, CONVEYOR_TIER_KEY);
    }

    public static TraceabilityPredicate robotArmCasings() {
        return tieredCasing(() -> VTMetaBlocks.ROBOT_ARM_CASING, ROBOT_ARM_TIER_KEY);
    }

    public static TraceabilityPredicate emitterCasings() {
        return tieredCasing(() -> VTMetaBlocks.EMITTER_CASING, EMITTER_TIER_KEY);
    }

    public static TraceabilityPredicate sensorCasings() {
        return tieredCasing(() -> VTMetaBlocks.SENSOR_CASING, SENSOR_TIER_KEY);
    }

    public static TraceabilityPredicate fieldGenCasings() {
        return tieredCasing(() -> VTMetaBlocks.FIELD_GEN_CASING, FIELD_GEN_TIER_KEY);
    }

    public interface IFilterHatch {

        boolean hasValidFilter();

        int getFilterTier();

        double getFilterEfficiency();

        void damageFilter(int amount);
    }

    // Ключ и пределы давления (в барах) по индексу обшивки:
    // 0 = Сталь (5 бар), 1 = Alumina (50 бар), 2 = HSLA (150 бар),
    // 3 = Maraging 300 (400 бар), 4 = Hastelloy X (700 бар), 5 = High-Temp Isostatic Casing (1000 бар)
    public static final String HIF_CASING_TIER_KEY = "HIFCasingTier";
    public static final int[] HIF_PRESSURE_LIMITS = { 50, 150, 400, 700, 1000 };

    public static IBlockState[] getHIFPressureCasings() {
        return new IBlockState[] {
                MetaBlocks.METAL_CASING.getState(BlockMetalCasing.MetalCasingType.STEEL_SOLID),
                VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                        .getState(VTBlockLargeMultiblockCasing.CasingType.ALUMINA_ISOLATING_CASING),
                VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                        .getState(VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING),
                VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getState(VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL),
                VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                        .getState(VTBlockLargeMultiblockCasing.CasingType.HASTELLOY_X_CASING)
        };
    }

    /**
     * Предикат обшивок давления HIF: все обшивки в структуре должны быть одного тира,
     * а индекс блока в массиве определяет максимальное давление в камере.
     */
    public static TraceabilityPredicate hifPressureCasings() {
        IBlockState[] tiers = getHIFPressureCasings();
        return new TraceabilityPredicate(blockWorldState -> {
            IBlockState state = blockWorldState.getBlockState();
            for (int i = 0; i < tiers.length; i++) {
                if (state.equals(tiers[i])) {
                    Object existing = blockWorldState.getMatchContext().getOrPut(HIF_CASING_TIER_KEY, i);
                    if (!existing.equals(i)) {
                        blockWorldState
                                .setError(new PatternStringError("gtvoidtech.multiblock.pattern.error.tiered_casing"));
                        return false;
                    }
                    return true;
                }
            }
            return false;
        }, () -> Arrays.stream(tiers)
                .map(s -> new gregtech.api.util.BlockInfo(s, null))
                .toArray(gregtech.api.util.BlockInfo[]::new));
    }
}
