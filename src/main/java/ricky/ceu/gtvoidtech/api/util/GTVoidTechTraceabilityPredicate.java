package ricky.ceu.gtvoidtech.api.util;

import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Supplier;

import net.minecraft.block.state.IBlockState;

import gregtech.api.capability.IMufflerHatch;
import gregtech.api.metatileentity.multiblock.MultiblockAbility;
import gregtech.api.metatileentity.multiblock.MultiblockControllerBase;
import gregtech.api.pattern.PatternStringError;
import gregtech.api.pattern.TraceabilityPredicate;

import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.BlockRotatableTierCasing;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.abilities;

@SuppressWarnings("unused")
public final class GTVoidTechTraceabilityPredicate {

    private GTVoidTechTraceabilityPredicate() {}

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
        return new TraceabilityPredicate(blockWorldState -> {
            IBlockState state = blockWorldState.getBlockState();
            if (state.getBlock() instanceof gregtech.common.blocks.BlockWireCoil) {
                gregtech.api.block.IHeatingCoilBlockStats stats =
                        ((gregtech.common.blocks.BlockWireCoil) state.getBlock()).getState(state);
                if (stats.getCoilTemperature() >= minTemperature) {
                    blockWorldState.getMatchContext().set("CoilType", stats);
                    return true;
                }
            }
            return false;
        }, () -> Arrays.stream(gregtech.common.blocks.BlockWireCoil.CoilType.values())
                .filter(c -> c.getCoilTemperature() >= minTemperature)
                .map(c -> new gregtech.api.util.BlockInfo(
                        gregtech.common.blocks.MetaBlocks.WIRE_COIL.getState(c), null))
                .toArray(gregtech.api.util.BlockInfo[]::new));
    }


    // Способность для регистрации люка в многоблоках:
    public static final MultiblockAbility<IFilterHatch> FILTER_HATCH_ABILITY =
            new MultiblockAbility<>("vt_filter_hatch");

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
}
