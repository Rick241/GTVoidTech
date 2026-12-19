package ricky.ceu.gtvoidtech.api.util;

import net.minecraft.util.ResourceLocation;

import org.jetbrains.annotations.NotNull;

import gregtech.api.recipes.RecipeBuilder;

import ricky.ceu.gtvoidtech.GTVoidTech;
import ricky.ceu.gtvoidtech.api.recipes.recipeproperties.QubitProperty;

public final class GTVoidTechUtil {

    private GTVoidTechUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static <T extends RecipeBuilder<T>> T withQubits(T builder, int qubits) {
        builder.applyProperty(QubitProperty.getInstance(), qubits);
        return builder;
    }

    @NotNull
    public static ResourceLocation vtid(@NotNull String path) {
        return new ResourceLocation(GTVoidTech.MODID, path);
    }
}
