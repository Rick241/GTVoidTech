package ricky.ceu.gtvoidtech.api.recipes.properties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

import gregtech.api.recipes.recipeproperties.RecipeProperty;

public class HIF_PressureProperty extends RecipeProperty<Integer> {

    public static final String KEY = "pressure";
    private static HIF_PressureProperty INSTANCE;

    protected HIF_PressureProperty() {
        super(KEY, Integer.class);
    }

    public static HIF_PressureProperty getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new HIF_PressureProperty();
        }
        return INSTANCE;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void drawInfo(Minecraft minecraft, int x, int y, int color, Object value) {
        minecraft.fontRenderer.drawString(
                I18n.format("gtvoidtech.recipe.hif.pressure", castValue(value)),
                x, y, 0x111111
        );
    }
}
