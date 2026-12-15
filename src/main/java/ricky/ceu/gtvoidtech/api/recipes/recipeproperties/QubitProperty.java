package ricky.ceu.gtvoidtech.api.recipes.recipeproperties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

import gregtech.api.recipes.recipeproperties.RecipeProperty;

public class QubitProperty extends RecipeProperty<Integer> {

    public static final String KEY = "qubit";
    private static QubitProperty INSTANCE;

    protected QubitProperty() {
        super(KEY, Integer.class);
    }

    public static QubitProperty getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new QubitProperty();
        }
        return INSTANCE;
    }

    @Override
    public void drawInfo(Minecraft minecraft, int x, int y, int color, Object value) {
        minecraft.fontRenderer.drawString(
                I18n.format("gtvoidtech.recipe.qubit", castValue(value)), x, y, color);
    }
}
