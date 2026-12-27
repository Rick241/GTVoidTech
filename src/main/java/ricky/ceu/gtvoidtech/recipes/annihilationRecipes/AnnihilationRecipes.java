package ricky.ceu.gtvoidtech.recipes.annihilationRecipes;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.ENERGY_CLUSTER;
import static gregtech.common.items.MetaItems.FIELD_GENERATOR_UV;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;
import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;
import static ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities.ANTIMATTER_HATCH;

import net.minecraft.item.ItemStack;

import gregtech.api.capability.GregtechCapabilities;
import gregtech.api.capability.IElectricItem;
import gregtech.common.metatileentities.MetaTileEntities;

import ricky.ceu.gtvoidtech.common.item.behaviors.AntimatterCellBehavior;

public class AnnihilationRecipes {

    public static void init() {
        // 1. Крафт пустой капсулы сдерживания антиматерии (Assembly Line)
        ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(plate, Baryonic_Bedrock_Alloy, 4)
                .input(FIELD_GENERATOR_UV, 2)
                .input(ENERGY_CLUSTER, 1)
                .input(OPTICAL_CIRCUIT_NANO_COMPUTER, 2)
                .input(wireGtSingle, EnrichedNaquadahTriniumEuropiumDuranide, 8)
                .fluidInputs(SolderingAlloy.getFluid(2304), OpticalCoolant.getFluid(1000))
                .output(ANTIMATTER_CONTAINMENT_CELL, 1)
                .stationResearch(b -> b
                        .researchStack(FIELD_GENERATOR_UV.getStackForm())
                        .CWUt(256)
                        .EUt(VA[UHV]))
                .duration(600).EUt(VA[UIV]).buildAndRegister();

        // 2. Крафт капсульного порта антиматерии
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(MetaTileEntities.ITEM_IMPORT_BUS[UHV])
                .input(FIELD_GENERATOR_UV, 2)
                .input(plate, Baryonic_Bedrock_Alloy, 4)
                .input(OPTICAL_CIRCUIT_PROCESSOR, 2)
                .fluidInputs(SolderingAlloy.getFluid(1152))
                .outputs(ANTIMATTER_HATCH.getStackForm())
                .duration(400).EUt(VA[UIV]).buildAndRegister();

        // 3. Заправка капсулы плазмой антиматерии (выход сразу с полным зарядом 1B EU!)
        ItemStack chargedEmpty = ANTIMATTER_CONTAINMENT_CELL.getStackForm();
        IElectricItem elEmpty = chargedEmpty.getCapability(GregtechCapabilities.CAPABILITY_ELECTRIC_ITEM, null);
        if (elEmpty != null) elEmpty.charge(AntimatterCellBehavior.MAX_CHARGE_EU, UHV, true, false);

        ItemStack chargedFull = chargedEmpty.copy();
        AntimatterCellBehavior.setAntimatterAmount(chargedFull, 1000);

        CANNER_RECIPES.recipeBuilder()
                .inputs(chargedEmpty)
                .fluidInputs(Antimatter.getPlasma(1000))
                .outputs(chargedFull)
                .duration(200).EUt(VA[UIV]).buildAndRegister();

        // 4. Переработка отработанного шлака бланкета (центрифугирование)
        CENTRIFUGE_RECIPES.recipeBuilder()
                .input(dust, SpentLeadBlanket, 5)
                .output(dust, Lead, 4)
                .chancedOutput(dust, Thorium, 1, 2500, 500)
                .duration(300).EUt(VA[LuV]).buildAndRegister();

        CENTRIFUGE_RECIPES.recipeBuilder()
                .input(dust, TritiatedLithiumSlag, 5)
                .output(dust, Lithium, 4)
                .fluidOutputs(Tritium.getFluid(1000))
                .duration(300).EUt(VA[ZPM]).buildAndRegister();
    }
}
