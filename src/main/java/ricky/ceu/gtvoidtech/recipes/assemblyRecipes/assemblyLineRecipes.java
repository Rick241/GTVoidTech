package ricky.ceu.gtvoidtech.recipes.assemblyRecipes;

import net.minecraft.item.ItemStack;

import gregtech.api.GTValues;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.common.items.MetaItems;
import gregtech.common.metatileentities.MetaTileEntities;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import appeng.api.AEApi;
import appeng.api.definitions.IMaterials;
import appeng.api.definitions.IParts;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import ricky.ceu.gtvoidtech.recipes.massSpectrometrRecipes.massSpectormetrRecipes;

import static gregtech.api.unification.material.Materials.SamariumMagnetic;
import static gregtech.api.unification.ore.OrePrefix.stickLong;
import static gregtech.common.items.MetaItems.EMITTER_UHV;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.PolyetherEtherKetone;
import static ricky.ceu.gtvoidtech.common.block.VTMetaBlocks.SENSOR_CASING;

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

        // 1. Electric Motor (UHV)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(stickLong, SamariumMagnetic, 1)
                .input(stickLong, Neutronium, 4)
                .input(ring, Neutronium, 4)
                .input(round, Neutronium, 8)
                .input(wireFine, RutheniumTriniumAmericiumNeutronate, 64)
                .input(wireFine, RutheniumTriniumAmericiumNeutronate, 64)
                .input(cableGtSingle, Europium, 2)
                .fluidInputs(SolderingAlloy.getFluid(576))
                .fluidInputs(Lubricant.getFluid(1000))
                .fluidInputs(PolyetherEtherKetone.getFluid(576))
                .output(ELECTRIC_MOTOR_UHV)
                .stationResearch(b -> b
                        .researchStack(ELECTRIC_MOTOR_UV.getStackForm())
                        .CWUt(64)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        // 2. Electric Piston (UHV)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(ELECTRIC_MOTOR_UHV, 1)
                .input(plate, Neutronium, 4)
                .input(ring, Neutronium, 4)
                .input(round, Neutronium, 16)
                .input(stick, Neutronium, 4)
                .input(gear, Neutronium, 1)
                .input(gearSmall, Neutronium, 2)
                .input(cableGtSingle, Europium, 2)
                .fluidInputs(SolderingAlloy.getFluid(576))
                .fluidInputs(Lubricant.getFluid(1000))
                .fluidInputs(PolyetherEtherKetone.getFluid(576))
                .output(ELECTRIC_PISTON_UHV)
                .stationResearch(b -> b
                        .researchStack(ELECTRIC_PISTON_UV.getStackForm())
                        .CWUt(64)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        // 3. Conveyor Module (UHV)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(ELECTRIC_MOTOR_UHV, 2)
                .input(plate, Neutronium, 2)
                .input(ring, Neutronium, 4)
                .input(round, Neutronium, 16)
                .input(screw, Neutronium, 4)
                .input(cableGtSingle, Europium, 2)
                .fluidInputs(SolderingAlloy.getFluid(576))
                .fluidInputs(Lubricant.getFluid(1000))
                .fluidInputs(SiliconeRubber.getFluid(2304))
                .fluidInputs(PolyetherEtherKetone.getFluid(576))
                .output(CONVEYOR_MODULE_UHV)
                .stationResearch(b -> b
                        .researchStack(CONVEYOR_MODULE_UV.getStackForm())
                        .CWUt(64)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        // 4. Electric Pump (UHV)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(ELECTRIC_MOTOR_UHV, 1)
                .input(pipeLargeFluid, Neutronium, 1)
                .input(plate, Neutronium, 2)
                .input(screw, Neutronium, 8)
                .input(ring, SiliconeRubber, 16)
                .input(rotor, Neutronium, 1)
                .input(cableGtSingle, Europium, 2)
                .fluidInputs(SolderingAlloy.getFluid(576))
                .fluidInputs(Lubricant.getFluid(1000))
                .fluidInputs(PolyetherEtherKetone.getFluid(576))
                .output(ELECTRIC_PUMP_UHV)
                .stationResearch(b -> b
                        .researchStack(ELECTRIC_PUMP_UV.getStackForm())
                        .CWUt(64)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        // 5. Robot Arm (UHV)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(stickLong, Neutronium, 4)
                .input(gear, Neutronium, 1)
                .input(gearSmall, Neutronium, 3)
                .input(ELECTRIC_MOTOR_UHV, 2)
                .input(ELECTRIC_PISTON_UHV, 1)
                .input(circuit, MarkerMaterials.Tier.UHV, 1)
                .input(circuit, MarkerMaterials.Tier.UV, 2)
                .input(circuit, MarkerMaterials.Tier.ZPM, 4)
                .input(cableGtSingle, Europium, 4)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .fluidInputs(Lubricant.getFluid(1000))
                .fluidInputs(PolyetherEtherKetone.getFluid(576))
                .output(ROBOT_ARM_UHV)
                .stationResearch(b -> b
                        .researchStack(ROBOT_ARM_UV.getStackForm())
                        .CWUt(64)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        // 6. Field Generator (UHV)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(frameGt, Neutronium, 1)
                .input(plate, Neutronium, 6)
                .input(GRAVI_STAR, 1)
                .input(EMITTER_UHV, 2)
                .input(circuit, MarkerMaterials.Tier.UHV, 2)
                .input(wireFine, RutheniumTriniumAmericiumNeutronate, 64)
                .input(wireFine, RutheniumTriniumAmericiumNeutronate, 64)
                .input(cableGtSingle, Europium, 4)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .fluidInputs(PolyetherEtherKetone.getFluid(1152))
                .output(FIELD_GENERATOR_UHV)
                .stationResearch(b -> b
                        .researchStack(FIELD_GENERATOR_UV.getStackForm())
                        .CWUt(96)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        // 7. Emitter (UHV)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(frameGt, HSLA_Steel, 1)
                .input(ELECTRIC_MOTOR_UHV, 1)
                .input(stickLong, Neutronium, 4)
                .input(GRAVI_STAR, 1)
                .input(circuit, MarkerMaterials.Tier.UHV, 2)
                .input(foil, GalliumNitride, 64)
                .input(foil, PolyetherEtherKetone, 32)
                .input(cableGtSingle, Europium, 4)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .fluidInputs(PolyetherEtherKetone.getFluid(576))
                .output(EMITTER_UHV)
                .stationResearch(b -> b
                        .researchStack(EMITTER_UV.getStackForm())
                        .CWUt(64)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        // 8. Sensor (UHV)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(frameGt, HSLA_Steel, 1)
                .input(ELECTRIC_MOTOR_UHV, 1)
                .input(plate, Neutronium, 4)
                .input(GRAVI_STAR, 1)
                .input(circuit, MarkerMaterials.Tier.UHV, 2)
                .input(foil, GrapheneOxide, 64)
                .input(foil, PolyetherEtherKetone, 32)
                .input(cableGtSingle, Europium, 4)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .fluidInputs(PolyetherEtherKetone.getFluid(576))
                .output(SENSOR_UHV)
                .stationResearch(b -> b
                        .researchStack(SENSOR_UV.getStackForm())
                        .CWUt(64)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UHV]).buildAndRegister();

        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(OrePrefix.plate, Graphene, 16)
                .input(circuit, MarkerMaterials.Tier.LuV, 4)
                .input(SENSOR_ZPM, 2)
                .input(EMITTER_ZPM,4)
                .input(cableGtSingle, NaquadahAlloy, 16)
                .input(frameGt, NaquadahAlloy)
                .output(VTMetaTileEntities.VOID_RIFT_SCANNER)
                .stationResearch(b -> b
                        .researchStack(new ItemStack(VTMetaBlocks.SENSOR_CASING, 1, 5))
                        .CWUt(32)
                        .EUt(VA[ZPM]))
                .duration(600).EUt(VA[ZPM]).buildAndRegister();

        /*
         * // 1. Входной энергетический люк UIV (2A)
         * RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
         * .inputs(MetaTileEntities.HULL[GTValues.UIV].getStackForm())
         * .input(OrePrefix.cableGtSingle, Materials.Neutronium, 4)
         * .input(MetaItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 4)
         * .input(OrePrefix.circuit, MarkerMaterials.Tier.UIV, 2)
         * .input(MetaItems.FIELD_GENERATOR_UHV, 2)
         * .fluidInputs(
         * Materials.SolderingAlloy.getFluid(1152),
         * Materials.Neutronium.getFluid(576)
         * )
         * .outputs(VTMetaTileEntities.ENERGY_INPUT_HATCH_UIV.getStackForm())
         * .scannerResearch(b -> b
         * .researchStack(MetaTileEntities.ENERGY_INPUT_HATCH[GTValues.UHV].getStackForm())
         * .EUt(GTValues.VA[GTValues.UHV])
         * .duration(1200))
         * .EUt(GTValues.VA[GTValues.UIV])
         * .duration(600)
         * .buildAndRegister();
         *
         * // 2. Выходной энергетический люк UIV (2A)
         * RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
         * .inputs(MetaTileEntities.HULL[GTValues.UIV].getStackForm())
         * .input(OrePrefix.spring, Materials.Neutronium, 4)
         * .input(MetaItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 4)
         * .input(OrePrefix.circuit, MarkerMaterials.Tier.UIV, 2)
         * .input(MetaItems.EMITTER_UHV, 2)
         * .fluidInputs(
         * Materials.SolderingAlloy.getFluid(1152),
         * Materials.Neutronium.getFluid(576)
         * )
         * .outputs(VTMetaTileEntities.ENERGY_OUTPUT_HATCH_UIV.getStackForm())
         * .scannerResearch(b -> b
         * .researchStack(MetaTileEntities.ENERGY_OUTPUT_HATCH[GTValues.UHV].getStackForm())
         * .EUt(GTValues.VA[GTValues.UHV])
         * .duration(1200))
         * .EUt(GTValues.VA[GTValues.UIV])
         * .duration(600)
         * .buildAndRegister();
         *
         * // 3. 4A Входной энергетический люк UIV
         * RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
         * .inputs(VTMetaTileEntities.ENERGY_INPUT_HATCH_UIV.getStackForm(2))
         * .input(OrePrefix.cableGtQuadruple, Materials.Neutronium, 4)
         * .input(MetaItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 8)
         * .input(OrePrefix.circuit, MarkerMaterials.Tier.UIV, 4)
         * .fluidInputs(
         * Materials.SolderingAlloy.getFluid(2304),
         * Materials.Neutronium.getFluid(1152)
         * )
         * .outputs(VTMetaTileEntities.ENERGY_INPUT_HATCH_4A_UIV.getStackForm())
         * .stationResearch(b -> b
         * .researchStack(VTMetaTileEntities.ENERGY_INPUT_HATCH_UIV.getStackForm())
         * .CWUt(128)
         * .EUt(GTValues.VA[GTValues.UIV]))
         * .EUt(GTValues.VA[GTValues.UIV])
         * .duration(800)
         * .buildAndRegister();
         *
         * // 4. 16A Входной энергетический люк UIV
         * RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
         * .inputs(VTMetaTileEntities.ENERGY_INPUT_HATCH_4A_UIV.getStackForm(4))
         * .input(OrePrefix.cableGtHex, Materials.Neutronium, 4)
         * .input(MetaItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 16)
         * .input(OrePrefix.circuit, MarkerMaterials.Tier.UIV, 8)
         * .input(MetaItems.FIELD_GENERATOR_UHV, 4)
         * .fluidInputs(
         * Materials.SolderingAlloy.getFluid(4608),
         * Materials.Neutronium.getFluid(2304)
         * )
         * .outputs(VTMetaTileEntities.ENERGY_INPUT_HATCH_16A_UIV.getStackForm())
         * .stationResearch(b -> b
         * .researchStack(VTMetaTileEntities.ENERGY_INPUT_HATCH_4A_UIV.getStackForm())
         * .CWUt(256)
         * .EUt(GTValues.VA[GTValues.UIV]))
         * .EUt(GTValues.VA[GTValues.UIV])
         * .duration(1200)
         * .buildAndRegister();
         * // 5. Входной жидкостный люк UIV
         * RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
         * .inputs(MetaTileEntities.HULL[GTValues.UIV].getStackForm())
         * .input(MetaItems.ELECTRIC_PUMP_UHV, 2)
         * .input(OrePrefix.pipeLargeFluid, Materials.Neutronium, 4)
         * .input(OrePrefix.circuit, MarkerMaterials.Tier.UIV, 2)
         * .fluidInputs(
         * Materials.SolderingAlloy.getFluid(1152),
         * Materials.Polytetrafluoroethylene.getFluid(1152)
         * )
         * .outputs(VTMetaTileEntities.FLUID_IMPORT_HATCH_UIV.getStackForm())
         * .scannerResearch(b -> b
         * .researchStack(MetaTileEntities.FLUID_IMPORT_HATCH[GTValues.UHV].getStackForm())
         * .EUt(GTValues.VA[GTValues.UHV])
         * .duration(1200))
         * .EUt(GTValues.VA[GTValues.UIV])
         * .duration(600)
         * .buildAndRegister();
         * // 6. Выходной жидкостный люк UIV
         * RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
         * .inputs(MetaTileEntities.HULL[GTValues.UIV].getStackForm())
         * .input(MetaItems.ELECTRIC_PUMP_UHV, 2)
         * .input(OrePrefix.pipeHugeFluid, Materials.Neutronium, 4)
         * .input(OrePrefix.circuit, MarkerMaterials.Tier.UIV, 2)
         * .fluidInputs(
         * Materials.SolderingAlloy.getFluid(1152),
         * Materials.Polybenzimidazole.getFluid(1152)
         * )
         * .outputs(VTMetaTileEntities.FLUID_EXPORT_HATCH_UIV.getStackForm())
         * .scannerResearch(b -> b
         * .researchStack(MetaTileEntities.FLUID_EXPORT_HATCH[GTValues.UHV].getStackForm())
         * .EUt(GTValues.VA[GTValues.UHV])
         * .duration(1200))
         * .EUt(GTValues.VA[GTValues.UIV])
         * .duration(600)
         * .buildAndRegister();
         * // 7. 4A Выходной энергетический люк UIV
         * RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
         * .inputs(VTMetaTileEntities.ENERGY_OUTPUT_HATCH_UIV.getStackForm(2))
         * .input(OrePrefix.cableGtQuadruple, Materials.Neutronium, 4)
         * .input(MetaItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 8)
         * .input(OrePrefix.circuit, MarkerMaterials.Tier.UIV, 4)
         * .input(MetaItems.EMITTER_UHV, 2)
         * .fluidInputs(
         * Materials.SolderingAlloy.getFluid(2304),
         * Materials.Neutronium.getFluid(1152)
         * )
         * .outputs(VTMetaTileEntities.ENERGY_OUTPUT_HATCH_4A_UIV.getStackForm())
         * .stationResearch(b -> b
         * .researchStack(VTMetaTileEntities.ENERGY_OUTPUT_HATCH_UIV.getStackForm())
         * .CWUt(128)
         * .EUt(GTValues.VA[GTValues.UIV]))
         * .EUt(GTValues.VA[GTValues.UIV])
         * .duration(800)
         * .buildAndRegister();
         * // 8. 16A Выходной энергетический люк UIV
         * RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
         * .inputs(VTMetaTileEntities.ENERGY_OUTPUT_HATCH_4A_UIV.getStackForm(4))
         * .input(OrePrefix.cableGtHex, Materials.Neutronium, 4)
         * .input(MetaItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 16)
         * .input(OrePrefix.circuit, MarkerMaterials.Tier.UIV, 8)
         * .input(MetaItems.EMITTER_UHV, 4)
         * .fluidInputs(
         * Materials.SolderingAlloy.getFluid(4608),
         * Materials.Neutronium.getFluid(2304)
         * )
         * .outputs(VTMetaTileEntities.ENERGY_OUTPUT_HATCH_16A_UIV.getStackForm())
         * .stationResearch(b -> b
         * .researchStack(VTMetaTileEntities.ENERGY_OUTPUT_HATCH_4A_UIV.getStackForm())
         * .CWUt(256)
         * .EUt(GTValues.VA[GTValues.UIV]))
         * .EUt(GTValues.VA[GTValues.UIV])
         * .duration(1200)
         * .buildAndRegister();
         *
         */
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
