package ricky.ceu.gtvoidtech.api.recipes.properties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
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

    @SideOnly(Side.CLIENT)
    @Override
    public void drawInfo(Minecraft minecraft, int x, int y, int color, Object value) {
        minecraft.fontRenderer.drawString(
                I18n.format("gtvoidtech.recipe.hif.quality", castValue(value)) + "%",
                x, y, 0x111111
        );
    }

}
