package ricky.ceu.gtvoidtech.recipes.assemblyRecipes;

import net.minecraft.item.ItemStack;

import gregtech.api.GTValues;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.common.metatileentities.MetaTileEntities;

import appeng.api.AEApi;
import appeng.api.definitions.IMaterials;
import appeng.api.definitions.IParts;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

public class assemblyLineRecipes {

    public static void init() {
        IParts aeParts = AEApi.instance().definitions().parts();
        IMaterials aeMaterials = AEApi.instance().definitions().materials();

        // Предметные и жидкостные плоскости формирования/истребления напрямую из AE2UEL API
        ItemStack formationPlane = aeParts.formationPlane().maybeStack(1).orElse(ItemStack.EMPTY);
        ItemStack annihilationPlane = aeParts.annihilationPlane().maybeStack(1).orElse(ItemStack.EMPTY);
        ItemStack fluidFormationPlane = aeParts.fluidFormationnPlane().maybeStack(1).orElse(ItemStack.EMPTY);
        ItemStack fluidAnnihilationPlane = aeParts.fluidAnnihilationPlane().maybeStack(1).orElse(ItemStack.EMPTY);

        // Ядра формирования и истребления AE2
        ItemStack formationCore = aeMaterials.formationCore().maybeStack(1).orElse(ItemStack.EMPTY);
        ItemStack annihilationCore = aeMaterials.annihilationCore().maybeStack(1).orElse(ItemStack.EMPTY);

        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .inputs(MetaTileEntities.STOCKING_BUS_ME.getStackForm())   // МЕ Накопительный предметный люк (1 шт)
                .inputs(MetaTileEntities.STOCKING_HATCH_ME.getStackForm()) // МЕ Накопительный жидкостный люк (1 шт)
                .inputs(formationPlane)                                           // Плоскость формирования (1 шт)
                .inputs(annihilationPlane)                                        // Плоскость истребления (1 шт)
                .inputs(fluidFormationPlane)                                      // Жидкостная плоскость формирования
                                                                                  // (1 шт)
                .inputs(fluidAnnihilationPlane)                                   // Жидкостная плоскость истребления (1
                                                                                  // шт)
                .inputs(formationCore)                                            // Ядро формирования (1 шт)
                .inputs(annihilationCore)                                         // Ядро истребления (1 шт)
                .input(OrePrefix.circuit, MarkerMaterials.Tier.ZPM, 1)            // ZPM схема (1 шт)
                .fluidInputs(Materials.SodiumPotassium.getFluid(1000))            // Натрий-калий (1000 mB)
                .outputs(VTMetaTileEntities.PATTERN_HATCH.getStackForm())
                .stationResearch(b -> b
                        .researchStack(MetaTileEntities.STOCKING_BUS_ME.getStackForm())
                        .CWUt(16)
                        .EUt(GTValues.VA[GTValues.LuV]))
                .duration(3000) // 2.5 минуты (150 сек * 20 тиков)
                .EUt(GTValues.VA[GTValues.LuV]) // 32,768 EU/t (LuV)
                .buildAndRegister();
    }
}
