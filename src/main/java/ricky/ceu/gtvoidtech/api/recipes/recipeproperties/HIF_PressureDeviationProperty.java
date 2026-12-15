package ricky.ceu.gtvoidtech.api.recipes.recipeproperties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import gregtech.api.recipes.recipeproperties.RecipeProperty;

public class HIF_PressureDeviationProperty extends RecipeProperty<Boolean> {

    public static final String KEY = "hif_pressure_deviation";
    private static HIF_PressureDeviationProperty INSTANCE;

    private HIF_PressureDeviationProperty() {
        super(KEY, Boolean.class);
    }

    public static HIF_PressureDeviationProperty getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new HIF_PressureDeviationProperty();
        }
        return INSTANCE;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void drawInfo(Minecraft minecraft, int x, int y, int color, Object value) {
        if (Boolean.TRUE.equals(castValue(value))) {
            minecraft.fontRenderer.drawString(
                    I18n.format("gtvoidtech.recipe.hif.deviation_allowed"),
                    x, y, 0x8A4B08);
        }
    }
}
