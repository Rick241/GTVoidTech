package ricky.ceu.gtvoidtech.recipes.chainRecipes;

import gregtech.api.recipes.RecipeMaps;
import gregtech.common.items.MetaItems;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;
import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

public class chainPEEK {
    public static void init() {
        // 1. Фторбензол (Химический реактор, HV)
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[HV])
                .fluidInputs(Benzene.getFluid(1000))
                .fluidInputs(HydrofluoricAcid.getFluid(1000))
                .circuitMeta(1)
                .fluidOutputs(Fluorobenzene.getFluid(1000))
                .fluidOutputs(Hydrogen.getFluid(2000))
                .buildAndRegister();

        // 2. 4,4'-Дифторбензофенон (LCR, IV — 3 жидкости на вход, поэтому используем LARGE_CHEMICAL_RECIPES!)
        RecipeMaps.LARGE_CHEMICAL_RECIPES.recipeBuilder()
                .duration(200).EUt(VA[IV])
                .fluidInputs(Fluorobenzene.getFluid(2000))
                .fluidInputs(CarbonMonoxide.getFluid(1000))
                .fluidInputs(Chlorine.getFluid(2000))
                .circuitMeta(2)
                .fluidOutputs(Difluorobenzophenone.getFluid(1000))
                .fluidOutputs(HydrochloricAcid.getFluid(2000))
                .buildAndRegister();

        // 3. Гидрохинон из Фенола и Кислорода (Химический реактор, HV)
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(140).EUt(VA[HV])
                .fluidInputs(Phenol.getFluid(1000))
                .fluidInputs(Oxygen.getFluid(1000))
                .circuitMeta(1)
                .fluidOutputs(Hydroquinone.getFluid(1000))
                .buildAndRegister();

        // 4. Поликонденсация в расплавленный PEEK (LCR, LuV — точь-в-точь по вашему плану!)
        RecipeMaps.LARGE_CHEMICAL_RECIPES.recipeBuilder()
                .duration(240).EUt(VA[LuV])
                .fluidInputs(Difluorobenzophenone.getFluid(1000))
                .fluidInputs(Hydroquinone.getFluid(1000))
                .circuitMeta(1)
                .fluidOutputs(PolyetherEtherKetone.getFluid(1000))
                .fluidOutputs(HydrofluoricAcid.getFluid(2000))
                .buildAndRegister();
    }
}
