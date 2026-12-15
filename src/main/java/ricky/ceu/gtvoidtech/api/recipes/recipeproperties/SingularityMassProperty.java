package ricky.ceu.gtvoidtech.api.recipes.recipeproperties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

import gregtech.api.recipes.recipeproperties.RecipeProperty;

public class SingularityMassProperty extends RecipeProperty<Double> {

    public static final String KEY = "singularity_mass";
    private static SingularityMassProperty INSTANCE;

    private SingularityMassProperty() {
        super(KEY, Double.class);
    }

    public static SingularityMassProperty getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new SingularityMassProperty();
        }
        return INSTANCE;
    }

    @Override
    public void drawInfo(Minecraft minecraft, int x, int y, int color, Object value) {
        double massReq = castValue(value);
        minecraft.fontRenderer.drawString(
                I18n.format("gtvoidtech.recipe.singularity_mass", String.format("%.0f%%", massReq)),
                x, y, color);
    }
}
