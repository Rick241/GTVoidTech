package ricky.ceu.gtvoidtech.api.recipes.properties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import gregtech.api.util.TextFormattingUtil;
import gregtech.common.blocks.BlockWireCoil;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

import gregtech.api.recipes.recipeproperties.RecipeProperty;

public class HIF_TemperatureProperty extends RecipeProperty<Integer> {

    public static final String KEY = "temperature";
    private static HIF_TemperatureProperty INSTANCE;

    protected HIF_TemperatureProperty() {
        super(KEY, Integer.class);
    }

    public static HIF_TemperatureProperty getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new HIF_TemperatureProperty();
        }
        return INSTANCE;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void drawInfo(Minecraft minecraft, int x, int y, int color, Object value) {
        int temp = castValue(value);
        String coilName = "";
        for (BlockWireCoil.CoilType coil : BlockWireCoil.CoilType.values()) {
            if (coil.getCoilTemperature() >= temp) {
                coilName = " (" + I18n.format("tile.wire_coil." + coil.getName() + ".name") + ")";
                break;
            }
        }
        minecraft.fontRenderer.drawString(
                I18n.format("gtvoidtech.recipe.hif.temperature", TextFormattingUtil.formatNumbers(temp)) + coilName,
                x, y, 0x111111
        );
    }
}
