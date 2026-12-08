package ricky.ceu.gtvoidtech.recipes.chemicalRecipes;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import gregtech.api.GTValues;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;

import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;

public class singleChemReactorRecipes {

    public static void init() {
        // ==============Силан газ ============
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(160).EUt(VA[MV])
                .input(dust, Silicon, 1)
                .fluidInputs(Hydrogen.getFluid(4000))
                .circuitMeta(1)
                .fluidOutputs(Silane.getFluid(1000))
                .buildAndRegister();

        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(200).EUt(VA[HV])
                .fluidInputs(SiliconTetrachloride.getFluid(1000))
                .fluidInputs(Hydrogen.getFluid(8000))
                .circuitMeta(2)
                .fluidOutputs(Silane.getFluid(1000))
                .fluidOutputs(HydrochloricAcid.getFluid(4000))
                .buildAndRegister();

        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[HV])
                .fluidInputs(Silane.getFluid(1000))
                .fluidInputs(Methane.getFluid(1000))
                .circuitMeta(1)
                .output(dust, SiliconCarbide, 2)
                .fluidOutputs(Hydrogen.getFluid(8000))
                .buildAndRegister();

        // ============Тетрахлорид кремния============
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[MV])
                .input(dust, Silicon, 1)
                .fluidInputs(Chlorine.getFluid(4000))
                .circuitMeta(1)
                .fluidOutputs(SiliconTetrachloride.getFluid(1000))
                .buildAndRegister();

        // ============Карбид кремния============
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(140).EUt(VA[HV])
                .input(dust, Silicon, 1)
                .fluidInputs(Methane.getFluid(1000))
                .circuitMeta(2)
                .output(dust, SiliconCarbide, 2)
                .fluidOutputs(Hydrogen.getFluid(4000))
                .buildAndRegister();

        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder().duration(120).EUt(VA[LV])
                .input(dust, Aluminium, 2)
                .fluidInputs(Oxygen.getFluid(3000))
                .output(dust, Aluminum_oxide, 5)
                .buildAndRegister();

        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(200)
                .EUt(VA[HV])
                .input(dust, Graphite, 4)
                .input(dust, SodiumBisulfate, 2)
                .fluidInputs(SulfuricAcid.getFluid(2000))
                .fluidInputs(Oxygen.getFluid(2000))
                .output(dust, GrapheneOxide, 4)
                .output(dust, SodiumBisulfate, 2)
                .fluidOutputs(DilutedSulfuricAcid.getFluid(1000))
                .buildAndRegister();

        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(160)
                .EUt(VA[HV])
                .input(dust, Graphite, 2)
                .fluidInputs(NitrationMixture.getFluid(2000))
                .circuitMeta(1)
                .output(dust, GrapheneOxide, 2)
                .fluidOutputs(DilutedSulfuricAcid.getFluid(1000))
                .buildAndRegister();

        // Оксид графена + Водород -> Чистый Графен + Вода
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(120)
                .EUt(VA[HV])
                .input(dust, GrapheneOxide, 1)
                .fluidInputs(Hydrogen.getFluid(2000))
                .circuitMeta(1)
                .output(dust, Graphene, 1) // Базовый материал GTCEu!
                .fluidOutputs(Water.getFluid(1000))
                .buildAndRegister();

        // ============Получение триметилгаллия============
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(160)
                .EUt(VA[HV])
                .input(dust, Gallium, 1)
                .fluidInputs(Chloromethane.getFluid(3000))
                .circuitMeta(1)
                .fluidOutputs(Trimethylgallium.getFluid(1000))
                .fluidOutputs(Chlorine.getFluid(3000))
                .buildAndRegister();

        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(140)
                .EUt(VA[EV])
                .fluidInputs(Trimethylgallium.getFluid(1000))
                .fluidInputs(Ammonia.getFluid(1000))
                .circuitMeta(1)
                .output(dust, GalliumNitride, 2)
                .fluidOutputs(Methane.getFluid(3000))
                .buildAndRegister();

        // Синтез Улавливающего геля пустоты (1000 мБ)
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .input(OrePrefix.dust, Materials.SiliconeRubber, 1)
                .fluidInputs(Materials.Glycerol.getFluid(1000))
                .fluidInputs(Materials.DistilledWater.getFluid(1000))
                .circuitMeta(4)
                .fluidOutputs(VTMaterials.void_capture_gel.getFluid(1000))
                .duration(200)
                .EUt(GTValues.VA[GTValues.EV])
                .buildAndRegister();
    }
}
