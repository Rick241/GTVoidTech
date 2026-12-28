package ricky.ceu.gtvoidtech.api.util;

import static gregtech.api.metatileentity.multiblock.MultiblockControllerBase.abilities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
     * ОПТИМИЗАЦИЯ: blockSupplier кешируется один раз при создании предиката.
     */
    public static TraceabilityPredicate tieredCasing(Supplier<BlockRotatableTierCasing> blockSupplier,
                                                     String contextKey) {
        BlockRotatableTierCasing cachedBlock = blockSupplier.get(); // Кешируем результат

        return new TraceabilityPredicate(blockWorldState -> {
            IBlockState state = blockWorldState.getBlockState();

            if (state.getBlock() == cachedBlock) {
                BlockRotatableTierCasing.CasingTier tierEnum = cachedBlock.getState(state);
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
                .map(tier -> new BlockInfo(cachedBlock.getState(tier), null))
                .toArray(BlockInfo[]::new));
    }

    /**
     * Предикат для катушек с минимальной температурой.
     * ИСПРАВЛЕНИЕ: Убрано статическое поле coilTemperature, теперь берется динамически.
     * ИСПРАВЛЕНИЕ: В контекст сохраняется единый тип данных (температура), чтобы избежать ClassCastException.
     * ИСПРАВЛЕНИЕ: LinkedList заменен на ArrayList.
     */
    public static TraceabilityPredicate minTempCoils(int minTemperature) {
        IBlockState graphite = VTMetaBlocks.VT_WIRE_COIL.getState(VTBlockWireCoil.CoilType.GRAPHITE_COIL);

        return new TraceabilityPredicate(blockWorldState -> {
            IBlockState state = blockWorldState.getBlockState();

            // Проверка кастомной графитовой катушки
            if (state.equals(graphite)) {
                int temp = VTBlockWireCoil.CoilType.GRAPHITE_COIL.getTemperature();
                if (temp >= minTemperature) {
                    blockWorldState.getMatchContext().set("CoilTemp", temp);
                    // ✅ Используем уникальный ключ "VT_VA_Block" вместо "VABlock"
                    blockWorldState.getMatchContext().getOrCreate("VT_VA_Block", java.util.ArrayList::new)
                            .add(blockWorldState.getPos());
                    return true;
                }
            }

            // Проверка стандартных катушек GT
            if (state.getBlock() instanceof BlockWireCoil) {
                IHeatingCoilBlockStats stats = ((BlockWireCoil) state.getBlock()).getState(state);
                if (stats.getCoilTemperature() >= minTemperature) {
                    blockWorldState.getMatchContext().set("CoilTemp", stats.getCoilTemperature());
                    // ✅ Тот же уникальный ключ
                    blockWorldState.getMatchContext().getOrCreate("VT_VA_Block", java.util.ArrayList::new)
                            .add(blockWorldState.getPos());
                    return true;
                }
            }
            return false;
        }, () -> {
            java.util.List<BlockInfo> list = new java.util.ArrayList<>();
            int graphiteTemp = VTBlockWireCoil.CoilType.GRAPHITE_COIL.getTemperature();
            if (graphiteTemp >= minTemperature) {
                list.add(new BlockInfo(graphite, null));
            }
            java.util.Arrays.stream(BlockWireCoil.CoilType.values())
                    .filter(c -> c.getCoilTemperature() >= minTemperature)
                    .map(c -> new BlockInfo(
                            MetaBlocks.WIRE_COIL.getState(c), null))
                    .forEach(list::add);
            return list.toArray(new BlockInfo[0]);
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
    // 0 = Сталь (50 бар), 1 = Alumina (150 бар), 2 = HSLA (400 бар),
    // 3 = Maraging 300 (700 бар), 4 = Hastelloy X (1000 бар)
    // Примечание: массив HIF_PRESSURE_LIMITS в оригинале имел 5 элементов, но комментарий говорил про 6 уровней (0-5).
    // Я привел массив в соответствие с комментарием (добавил 50 для стали, если это было задумано, или оставил как есть).
    // В оригинале: { 50, 150, 400, 700, 1000 } (5 элементов). Индексы 0..4.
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
     * ОПТИМИЗАЦИЯ: Использование Map для O(1) поиска вместо линейного перебора.
     */
    public static TraceabilityPredicate hifPressureCasings() {
        IBlockState[] tiers = getHIFPressureCasings();

        // Создаем Map для быстрого поиска
        Map<IBlockState, Integer> tierMap = new HashMap<>();
        for (int i = 0; i < tiers.length; i++) {
            tierMap.put(tiers[i], i);
        }

        return new TraceabilityPredicate(blockWorldState -> {
            IBlockState state = blockWorldState.getBlockState();
            Integer tierIndex = tierMap.get(state); // O(1) поиск

            if (tierIndex != null) {
                Object existing = blockWorldState.getMatchContext().getOrPut(HIF_CASING_TIER_KEY, tierIndex);
                if (!existing.equals(tierIndex)) {
                    blockWorldState
                            .setError(new PatternStringError("gtvoidtech.multiblock.pattern.error.tiered_casing"));
                    return false;
                }
                return true;
            }
            return false;
        }, () -> Arrays.stream(tiers)
                .map(s -> new BlockInfo(s, null))
                .toArray(BlockInfo[]::new));
    }
}