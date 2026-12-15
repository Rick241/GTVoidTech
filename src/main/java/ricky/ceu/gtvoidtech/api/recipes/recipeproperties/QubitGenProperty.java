package ricky.ceu.gtvoidtech.api.recipes.recipeproperties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

import gregtech.api.recipes.recipeproperties.RecipeProperty;

public class QubitGenProperty extends RecipeProperty<Integer> {

    public static final String KEY = "qubit_gen";
    private static QubitGenProperty INSTANCE;

    protected QubitGenProperty() {
        super(KEY, Integer.class);
    }

    public static QubitGenProperty getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new QubitGenProperty();
        }
        return INSTANCE;
    }

    @Override
    public void drawInfo(Minecraft minecraft, int x, int y, int color, Object value) {
        minecraft.fontRenderer.drawString(
                I18n.format("gtvoidtech.recipe.qubit_gen", castValue(value)), x, y, color);
    }
}
