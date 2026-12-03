package ricky.ceu.gtvoidtech.api.recipes.properties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

import org.jetbrains.annotations.NotNull;

import gregtech.api.recipes.recipeproperties.RecipeProperty;

/**
 * Quality of the product. Only produced by Hot Isostatic Furnace recipes.
 * Применяется к каркасам и обшивкам через NBT на выходном предмете.
 */
public class HIF_QualityProperty extends RecipeProperty<Integer> {

    public static final String KEY = "quality";
    private static HIF_QualityProperty INSTANCE;

    protected HIF_QualityProperty() {
        super(KEY, Integer.class);
    }

    public static HIF_QualityProperty getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new HIF_QualityProperty();
        }
        return INSTANCE;
    }

    @Override
    public void drawInfo(@NotNull Minecraft minecraft, int x, int y, int color, Object value) {
        int val = castValue(value);
        String text = I18n.format("gtvoidtech.recipe.hif_quality", val);
        minecraft.fontRenderer.drawString(text, x, y, color);
    }
}
