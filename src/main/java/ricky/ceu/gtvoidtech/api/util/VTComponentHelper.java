package ricky.ceu.gtvoidtech.api.util;

import java.util.List;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import gregtech.api.GTValues;
import gregtech.api.pattern.PatternMatchContext;

public final class VTComponentHelper {

    private VTComponentHelper() {}

    public static int getTier(PatternMatchContext context, String key) {
        return context.getOrDefault(key, 0);
    }

    public static void appendComponentText(List<ITextComponent> textList,
                                           int motor, int piston, int pump, int conveyor,
                                           int robotArm, int emitter, int sensor, int fieldGen,
                                           double durMult, double euMult) {
        addLine(textList, "gtvoidtech.gui.comp.motor", motor);
        addLine(textList, "gtvoidtech.gui.comp.piston", piston);
        addLine(textList, "gtvoidtech.gui.comp.pump", pump);
        addLine(textList, "gtvoidtech.gui.comp.conveyor", conveyor);
        addLine(textList, "gtvoidtech.gui.comp.robot_arm", robotArm);
        addLine(textList, "gtvoidtech.gui.comp.emitter", emitter);
        addLine(textList, "gtvoidtech.gui.comp.sensor", sensor);
        addLine(textList, "gtvoidtech.gui.comp.field_gen", fieldGen);

        if (motor > 0 || piston > 0 || pump > 0 || conveyor > 0 ||
                robotArm > 0 || emitter > 0 || sensor > 0 || fieldGen > 0) {
            int durPct = (int) Math.round((durMult - 1.0) * 100);
            int euPct = (int) Math.round((euMult - 1.0) * 100);

            String durStr = (durPct <= 0 ? TextFormatting.GREEN : TextFormatting.RED) + (durPct > 0 ? "+" : "") +
                    durPct + "%";
            String euStr = (euPct <= 0 ? TextFormatting.GREEN : TextFormatting.RED) + (euPct > 0 ? "+" : "") + euPct +
                    "%";

            textList.add(new TextComponentString(
                    TextFormatting.GRAY + I18n.format("gtvoidtech.gui.comp.summary", durStr, euStr)));
        }
    }

    private static void addLine(List<ITextComponent> textList, String langKey, int tier) {
        if (tier > 0) {
            textList.add(new TextComponentString(
                    TextFormatting.GRAY + I18n.format(langKey) + ": " + GTValues.VNF[tier]));
        }
    }
}
