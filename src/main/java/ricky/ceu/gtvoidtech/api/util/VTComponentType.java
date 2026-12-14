package ricky.ceu.gtvoidtech.api.util;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import gregtech.api.GTValues;
import gregtech.api.pattern.PatternMatchContext;

public enum VTComponentType {

    MOTOR(GTVoidTechTraceabilityPredicate.MOTOR_TIER_KEY, "gtvoidtech.gui.comp.motor", 0.90, 1.05),
    PISTON(GTVoidTechTraceabilityPredicate.PISTON_TIER_KEY, "gtvoidtech.gui.comp.piston", 1.08, 1.00),
    PUMP(GTVoidTechTraceabilityPredicate.PUMP_TIER_KEY, "gtvoidtech.gui.comp.pump", 0.90, 1.06),
    CONVEYOR(GTVoidTechTraceabilityPredicate.CONVEYOR_TIER_KEY, "gtvoidtech.gui.comp.conveyor", 1.00, 1.05),
    ROBOT_ARM(GTVoidTechTraceabilityPredicate.ROBOT_ARM_TIER_KEY, "gtvoidtech.gui.comp.robot_arm", 0.90, 1.10),
    EMITTER(GTVoidTechTraceabilityPredicate.EMITTER_TIER_KEY, "gtvoidtech.gui.comp.emitter", 1.05, 0.93),
    SENSOR(GTVoidTechTraceabilityPredicate.SENSOR_TIER_KEY, "gtvoidtech.gui.comp.sensor", 0.95, 0.96),
    FIELD_GEN(GTVoidTechTraceabilityPredicate.FIELD_GEN_TIER_KEY, "gtvoidtech.gui.comp.field_gen", 1.00, 0.92);

    public static final VTComponentType[] VALUES = values();

    private final String contextKey;
    private final String langKey;
    private final double durationBase;
    private final double energyBase;

    VTComponentType(String contextKey, String langKey, double durationBase, double energyBase) {
        this.contextKey = contextKey;
        this.langKey = langKey;
        this.durationBase = durationBase;
        this.energyBase = energyBase;
    }

    public String getContextKey() {
        return contextKey;
    }

    public double calcDurationMult(int tier) {
        return tier > 0 ? Math.pow(durationBase, tier) : 1.0;
    }

    public double calcEnergyMult(int tier) {
        return tier > 0 ? Math.pow(energyBase, tier) : 1.0;
    }

    // =====================================================
    // УНИВЕРСАЛЬНЫЕ МЕТОДЫ ДЛЯ ЛЮБОГО КОНТРОЛЛЕРА И МИКСИНА
    // =====================================================

    public static Map<VTComponentType, Integer> readFromContext(PatternMatchContext context) {
        Map<VTComponentType, Integer> map = new EnumMap<>(VTComponentType.class);
        for (VTComponentType type : VALUES) {
            int tier = context.getOrDefault(type.contextKey, 0);
            if (tier > 0) {
                map.put(type, tier);
            }
        }
        return map;
    }

    public static double getTotalDurationMult(Map<VTComponentType, Integer> tiers) {
        double mult = 1.0;
        for (Map.Entry<VTComponentType, Integer> entry : tiers.entrySet()) {
            mult *= entry.getKey().calcDurationMult(entry.getValue());
        }
        return mult;
    }

    public static double getTotalEnergyMult(Map<VTComponentType, Integer> tiers) {
        double mult = 1.0;
        for (Map.Entry<VTComponentType, Integer> entry : tiers.entrySet()) {
            mult *= entry.getKey().calcEnergyMult(entry.getValue());
        }
        return mult;
    }

    public static int calcParallel(int baseParallel, Map<VTComponentType, Integer> tiers) {
        int bonus = tiers.getOrDefault(PISTON, 0) * 2 + tiers.getOrDefault(CONVEYOR, 0) * 2 +
                tiers.getOrDefault(ROBOT_ARM, 0);

        int parallel = bonus > 0 ? Math.max(baseParallel, 1) + bonus : baseParallel;

        if (tiers.containsKey(SENSOR) && parallel > 1) {
            parallel = Math.max(1, (int) Math.floor(parallel * 0.75));
        }
        return parallel;
    }

    public static boolean hasParallelBonus(Map<VTComponentType, Integer> tiers) {
        return tiers.containsKey(PISTON) || tiers.containsKey(CONVEYOR) || tiers.containsKey(ROBOT_ARM);
    }

    public static void appendDisplayText(List<ITextComponent> textList, Map<VTComponentType, Integer> tiers) {
        if (tiers.isEmpty()) return;

        for (VTComponentType type : VALUES) {
            int tier = tiers.getOrDefault(type, 0);
            if (tier > 0) {
                textList.add(new TextComponentString(
                        TextFormatting.GRAY + I18n.format(type.langKey) + ": " + GTValues.VNF[tier]));
            }
        }

        int durPct = (int) Math.round((getTotalDurationMult(tiers) - 1.0) * 100);
        int euPct = (int) Math.round((getTotalEnergyMult(tiers) - 1.0) * 100);

        String durStr = (durPct <= 0 ? TextFormatting.GREEN : TextFormatting.RED) + (durPct > 0 ? "+" : "") + durPct +
                "%";
        String euStr = (euPct <= 0 ? TextFormatting.GREEN : TextFormatting.RED) + (euPct > 0 ? "+" : "") + euPct + "%";

        textList.add(new TextComponentString(
                TextFormatting.GRAY + I18n.format("gtvoidtech.gui.comp.summary", durStr, euStr)));
    }
}
