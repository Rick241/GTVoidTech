package ricky.ceu.gtvoidtech.recipes.assemblyRecipes;

import gregtech.api.unification.OreDictUnifier;
import gregtech.common.items.MetaItems;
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
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import ricky.ceu.gtvoidtech.recipes.massSpectrometrRecipes.massSpectormetrRecipes;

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

        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .inputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.SPECTROMETER_CASING, 4))
                .input(OrePrefix.circuit, MarkerMaterials.Tier.UHV, 4)
                .input(MetaItems.SENSOR_UV, 4)
                .input(MetaItems.EMITTER_UV, 4)
                .input(MetaItems.FIELD_GENERATOR_UV, 2)
                .input(MetaItems.TOOL_DATA_ORB, 2)
                .input(OrePrefix.wireFine, Materials.EnrichedNaquadahTriniumEuropiumDuranide, 32)
                .input(OrePrefix.plateDense, Materials.Tritanium, 2)
                .fluidInputs(Materials.SolderingAlloy.getFluid(2880))
                .fluidInputs(Materials.Argon.getFluid(4000))
                .outputs(VTMetaTileEntities.MASS_SPECTROMETER.getStackForm())
                .stationResearch(b -> b
                        .researchStack(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                                VTBlockLargeMultiblockCasing.CasingType.MAGNETIC_SECTOR_CASING, 1))
                        .dataStack(MetaItems.TOOL_DATA_ORB.getStackForm())
                        .CWUt(450)
                        .EUt(GTValues.VA[GTValues.UV]))
                .duration(1200)
                .EUt(GTValues.VA[GTValues.UV])
                .buildAndRegister();

/*
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(OrePrefix.dust, VTMaterials.Vd, 4)
                // ... остальные ингредиенты вашего рецепта Сборочной линии ...
                .outputs(VTMetaItems.VOID_CORE.getStackForm())
                .stationResearch(b -> b
                        .researchStack(OreDictUnifier.get(OrePrefix.dust, VTMaterials.Vd, 1))
                        .researchId(massSpectormetrRecipes.VOID_ETHER_RESEARCH_ID)
                        .dataStack(MetaItems.TOOL_DATA_ORB.getStackForm())
                        .CWUt(512)
                        .EUt(GTValues.VA[GTValues.UV]))
                .duration(800)
                .EUt(GTValues.VA[GTValues.UHV])
                .buildAndRegister();
                */

        ItemStack identifiedVoidDust = OreDictUnifier.get(OrePrefix.dust, VTMaterials.Vd, 1);
        ItemStack analyzedOrb = massSpectormetrRecipes.getAnalyzedVoidEtherOrb();

        // Рецепт в Сборочной линии, который привязывает ID исследования к самой пыли Vd
        // (благодаря чему в Сфере данных пишется именно "- Эфир пустоты (Пыль)")
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(OrePrefix.dustTiny, VTMaterials.Vd, 4)
                .input(OrePrefix.dust, Materials.Neutronium, 1)
                .fluidInputs(Materials.Argon.getPlasma(100))
                .outputs(identifiedVoidDust)
                .stationResearch(b -> b
                        .researchStack(identifiedVoidDust)
                        .researchId(massSpectormetrRecipes.VOID_ETHER_RESEARCH_ID)
                        .dataStack(analyzedOrb)
                        .CWUt(450)
                        .EUt(GTValues.VA[GTValues.UV]))
                .duration(400)
                .EUt(GTValues.VA[GTValues.UV])
                .buildAndRegister();

        // Удаляем авто-рецепт из обычной Исследовательской станции,
        // чтобы Сферу данных с пылью Vd можно было получить ТОЛЬКО в Масс-спектрометре
        gregtech.api.recipes.Recipe researchRecipe = RecipeMaps.RESEARCH_STATION_RECIPES.findRecipe(
                Long.MAX_VALUE,
                java.util.Arrays.asList(MetaItems.TOOL_DATA_ORB.getStackForm(), identifiedVoidDust),
                java.util.Collections.emptyList());
        if (researchRecipe != null) {
            RecipeMaps.RESEARCH_STATION_RECIPES.removeRecipe(researchRecipe);
        }
    }
}
