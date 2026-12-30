package ricky.ceu.gtvoidtech.recipes.chainRecipes;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.recipes.GTRecipeHandler;
import gregtech.api.recipes.ingredients.IntCircuitIngredient;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;

public class chainPlatLine {

    public static void init() {
        // Расширяем лимиты жидкостных слотов для EBF и Большого электролизера
        BLAST_RECIPES.setMaxFluidOutputs(2);
        ELECTROLYZER_RECIPES.setMaxFluidInputs(2);

        // ============================================================
        // ШАГ 0: ЗАЧИСТКА СТАРОЙ ПЛАТИНОВОЙ ЛИНИИ GTCEu
        // ============================================================
        GTRecipeHandler.removeRecipesByInputs(CENTRIFUGE_RECIPES,
                new ItemStack[] { OreDictUnifier.get(dust, PlatinumGroupSludge, 6) },
                new FluidStack[] { AquaRegia.getFluid(6000) });

        GTRecipeHandler.removeRecipesByInputs(BLAST_RECIPES,
                new ItemStack[] { OreDictUnifier.get(dust, Cooperite, 1) },
                new FluidStack[] { Oxygen.getFluid(1000) });

        // 1. Удаление обычной плавки (микросхема №1, без газа)
        GTRecipeHandler.removeRecipesByInputs(BLAST_RECIPES,
                OreDictUnifier.get(OrePrefix.dust, Materials.Palladium, 1),
                IntCircuitIngredient.getIntegratedCircuit(1));

        // 2. Удаление ускоренной плавки с азотом (микросхема №2, 1000L Nitrogen)
        GTRecipeHandler.removeRecipesByInputs(BLAST_RECIPES,
                new ItemStack[] {
                        OreDictUnifier.get(OrePrefix.dust, Materials.Palladium, 1),
                        IntCircuitIngredient.getIntegratedCircuit(2)
                },
                new FluidStack[] {
                        Materials.Nitrogen.getFluid(1000)
                });

        GTRecipeHandler.removeRecipesByInputs(BLAST_RECIPES,
                new ItemStack[] { OreDictUnifier.get(dust, Cooperite, 3) },
                new FluidStack[] { Oxygen.getFluid(3000) });

        GTRecipeHandler.removeRecipesByInputs(CENTRIFUGE_RECIPES,
                OreDictUnifier.get(dust, Cooperite, 6));

        GTRecipeHandler.removeRecipesByInputs(CHEMICAL_RECIPES,
                new ItemStack[] { OreDictUnifier.get(dust, PalladiumRaw, 5) },
                new FluidStack[] { HydrochloricAcid.getFluid(1000) });

        GTRecipeHandler.removeRecipesByInputs(LARGE_CHEMICAL_RECIPES,
                new ItemStack[] { OreDictUnifier.get(dust, PalladiumRaw, 5) },
                new FluidStack[] { HydrochloricAcid.getFluid(1000) });

        GTRecipeHandler.removeRecipesByInputs(BLAST_RECIPES,
                OreDictUnifier.get(dust, IridiumMetalResidue, 1));
        GTRecipeHandler.removeRecipesByInputs(BLAST_RECIPES,
                OreDictUnifier.get(dust, Iridium, 1));
        GTRecipeHandler.removeRecipesByInputs(BLAST_RECIPES,
                OreDictUnifier.get(dust, Osmium, 1));
        GTRecipeHandler.removeRecipesByInputs(BLAST_RECIPES,
                new ItemStack[] { OreDictUnifier.get(dust, Iridium, 1) },
                new FluidStack[] { Argon.getFluid(1000) });
        GTRecipeHandler.removeRecipesByInputs(BLAST_RECIPES,
                new ItemStack[] { OreDictUnifier.get(dust, Osmium, 1) },
                new FluidStack[] { Argon.getFluid(1000) });

        // Удаление 6 ванильных рецептов получения шлама через NitricAcid (100 mB)
        Material[] pgmOres = { Chalcopyrite, Chalcocite, Bornite, Tetrahedrite, Pentlandite, Cooperite };
        for (Material ore : pgmOres) {
            GTRecipeHandler.removeRecipesByInputs(CHEMICAL_RECIPES,
                    new ItemStack[] { OreDictUnifier.get(crushedPurified, ore, 1) },
                    new FluidStack[] { NitricAcid.getFluid(100) });
            GTRecipeHandler.removeRecipesByInputs(LARGE_CHEMICAL_RECIPES,
                    new ItemStack[] { OreDictUnifier.get(crushedPurified, ore, 1) },
                    new FluidStack[] { NitricAcid.getFluid(100) });
        }

        HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(dust, Palladium, 1)
                .output(ingot, Palladium, 1)
                .pressure(150)
                .temperature(3000)
                .quality(5)
                .duration(400)
                .EUt(VA[EV])
                .buildAndRegister();

        // ============================================================
        // ШАГ 1: ПРОМЫШЛЕННОЕ ПОЛУЧЕНИЕ АНОДНОГО ШЛАМА ИЗ ВСЕХ 6 РУД (EV)
        // ============================================================
        // 1. Куперит (самая богатая руда МПГ -> 6 шлама из 8 руды)
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(crushedPurified, Cooperite, 8)
                .fluidInputs(SulfuricAcid.getFluid(4000), Oxygen.getFluid(4000))
                .output(dust, PlatinumGroupSludge, 6)
                .fluidOutputs(SulfuricCopperSolution.getFluid(2000), SulfurDioxide.getFluid(2000))
                .duration(600).EUt(VA[EV]).buildAndRegister();

        // 2. Пентландит (главная никелевая руда -> 4 шлама + сульфат никеля)
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(crushedPurified, Pentlandite, 16)
                .fluidInputs(SulfuricAcid.getFluid(6000), Oxygen.getFluid(6000))
                .output(dust, PlatinumGroupSludge, 4)
                .fluidOutputs(NickelSulfate.getFluid(4000), SulfurDioxide.getFluid(4000))
                .duration(800).EUt(VA[EV]).buildAndRegister();

        // 3. Борнит (медно-железная руда -> 3 шлама + медный купорос)
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(crushedPurified, Bornite, 16)
                .fluidInputs(SulfuricAcid.getFluid(4000), Oxygen.getFluid(4000))
                .output(dust, PlatinumGroupSludge, 3)
                .fluidOutputs(SulfuricCopperSolution.getFluid(4000), SulfurDioxide.getFluid(3000))
                .duration(700).EUt(VA[EV]).buildAndRegister();

        // 4. Халькопирит -> 2 шлама + медный купорос
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(crushedPurified, Chalcopyrite, 16)
                .fluidInputs(SulfuricAcid.getFluid(4000), Oxygen.getFluid(4000))
                .output(dust, PlatinumGroupSludge, 2)
                .fluidOutputs(SulfuricCopperSolution.getFluid(3000), SulfurDioxide.getFluid(3000))
                .duration(700).EUt(VA[EV]).buildAndRegister();

        // 5. Халькозин -> 2 шлама + много медного купороса
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(crushedPurified, Chalcocite, 16)
                .fluidInputs(SulfuricAcid.getFluid(4000), Oxygen.getFluid(4000))
                .output(dust, PlatinumGroupSludge, 2)
                .fluidOutputs(SulfuricCopperSolution.getFluid(5000), SulfurDioxide.getFluid(2000))
                .duration(650).EUt(VA[EV]).buildAndRegister();

        // 6. Тетраэдрит -> 2 шлама + сурьма в побочке
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(crushedPurified, Tetrahedrite, 16)
                .fluidInputs(SulfuricAcid.getFluid(4000), Oxygen.getFluid(4000))
                .output(dust, PlatinumGroupSludge, 2)
                .chancedOutput(dust, Antimony, 2, 5000, 500)
                .fluidOutputs(SulfuricCopperSolution.getFluid(3000), SulfurDioxide.getFluid(3000))
                .duration(750).EUt(VA[EV]).buildAndRegister();

        // ============================================================
        // ВСКРЫТИЕ ШЛАМА → pgm_insoluble_residue → pgm_concentrate
        // ============================================================
        // Первичное вскрытие: Au/Ag в побочке + раствор Pt/Pd
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(dust, PlatinumGroupSludge, 16)
                .fluidInputs(SulfuricAcid.getFluid(4000), HydrochloricAcid.getFluid(2000), Oxygen.getFluid(2000))
                .output(dust, pgm_insoluble_residue, 4)
                .chancedOutput(dust, Gold, 2, 7500, 500)
                .chancedOutput(dust, Silver, 3, 8500, 500)
                .fluidOutputs(platinum_group_leach.getFluid(4000), NickelSulfate.getFluid(1000))
                .duration(600).EUt(VA[IV]).buildAndRegister();

        // Довыщелачивание: 4 сырых остатка → 1 обогащённый концентрат
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(dust, pgm_insoluble_residue, 4)
                .fluidInputs(HydrochloricAcid.getFluid(4000), Chlorine.getFluid(2000))
                .output(dust, pgm_concentrate, 1)
                .fluidOutputs(platinum_group_leach.getFluid(3000))
                .duration(900).EUt(VA[IV]).buildAndRegister();

        // ============================================================
        // ШАГ 2: ВЫДЕЛЕНИЕ ПЛАТИНЫ И ПАЛЛАДИЯ
        // ============================================================
        LARGE_CHEMICAL_RECIPES.recipeBuilder()
                .fluidInputs(platinum_group_leach.getFluid(4000))
                .input(dust, AmmoniumChloride, 6)
                .output(dust, ammonium_hexachloroplatinate, 3)
                .fluidOutputs(palladium_enriched_solution.getFluid(3000))
                .duration(500).EUt(VA[IV]).buildAndRegister();

        LARGE_CHEMICAL_RECIPES.recipeBuilder()
                .fluidInputs(palladium_enriched_solution.getFluid(3000), Ammonia.getFluid(2000),
                        HydrochloricAcid.getFluid(1000))
                .output(dust, diamminedichloropalladium, 2)
                .fluidOutputs(DilutedHydrochloricAcid.getFluid(2000))
                .duration(450).EUt(VA[EV]).buildAndRegister();

        // ============================================================
        // ШАГ 3: ОТГОНКА ЛЕТУЧИХ ОКСИДОВ (RuO4, OsO4) И РАЗДЕЛЕНИЕ Ir / Rh
        // ============================================================
        CHEMICAL_PLANT_RECIPES.recipeBuilder()
                .input(dust, pgm_concentrate, 4)
                .fluidInputs(HydrochloricAcid.getFluid(4000), NitricAcid.getFluid(2000), Chlorine.getFluid(2000))
                .fluidOutputs(rhodium_iridium_leach.getFluid(4000), ruthenium_tetroxide_gas.getFluid(1000),
                        osmium_tetroxide_gas.getFluid(1000))
                .duration(1200).EUt(VA[IV]).buildAndRegister();

        CHEMICAL_RECIPES.recipeBuilder()
                .fluidInputs(ruthenium_tetroxide_gas.getFluid(1000), HydrochloricAcid.getFluid(4000))
                .input(dust, AmmoniumChloride, 2)
                .output(dust, ammonium_hexachlororuthenate, 2)
                .fluidOutputs(Chlorine.getFluid(2000), Water.getFluid(2000))
                .duration(400).EUt(VA[IV]).buildAndRegister();

        CHEMICAL_RECIPES.recipeBuilder()
                .fluidInputs(osmium_tetroxide_gas.getFluid(1000), Ethanol.getFluid(1000))
                .input(dust, SodiumHydroxide, 4)
                .output(dust, sodium_osmate, 2)
                .fluidOutputs(AceticAcid.getFluid(1000), Water.getFluid(2000))
                .duration(400).EUt(VA[IV]).buildAndRegister();

        LARGE_CHEMICAL_RECIPES.recipeBuilder()
                .fluidInputs(rhodium_iridium_leach.getFluid(4000), Chlorine.getFluid(1000))
                .input(dust, AmmoniumChloride, 8)
                .output(dust, ammonium_hexachloroiridate, 2)
                .output(dust, ammonium_hexachlororhodate, 2)
                .fluidOutputs(DilutedHydrochloricAcid.getFluid(2000))
                .duration(800).EUt(VA[IV]).buildAndRegister();

        // ============================================================
        // ШАГ 4: ВОССТАНОВЛЕНИЕ СОЛЕЙ ВОДОРОДОМ ДО ГУБОК (EBF) — 1:1
        // ============================================================
        // (NH4)2PtCl6 + 2H2 -> Pt + 6HCl + 2NH3
        BLAST_RECIPES.recipeBuilder()
                .input(dust, ammonium_hexachloroplatinate, 1)
                .fluidInputs(Hydrogen.getFluid(2000))
                .output(dust, platinum_sponge, 1)
                .fluidOutputs(HydrochloricAcid.getFluid(6000), Ammonia.getFluid(2000))
                .blastFurnaceTemp(1200)
                .duration(300).EUt(VA[IV]).buildAndRegister();

        // Pd(NH3)2Cl2 + H2 -> Pd + 2HCl + 2NH3
        BLAST_RECIPES.recipeBuilder()
                .input(dust, diamminedichloropalladium, 1)
                .fluidInputs(Hydrogen.getFluid(1000))
                .output(dust, palladium_sponge, 1)
                .fluidOutputs(HydrochloricAcid.getFluid(2000), Ammonia.getFluid(2000))
                .blastFurnaceTemp(1000)
                .duration(250).EUt(VA[EV]).buildAndRegister();

        // (NH4)2IrCl6 + 2H2 -> Ir + 6HCl + 2NH3
        BLAST_RECIPES.recipeBuilder()
                .input(dust, ammonium_hexachloroiridate, 1)
                .fluidInputs(Hydrogen.getFluid(2000))
                .output(dust, iridium_sponge, 1)
                .fluidOutputs(HydrochloricAcid.getFluid(6000), Ammonia.getFluid(2000))
                .blastFurnaceTemp(1600)
                .duration(400).EUt(VA[IV]).buildAndRegister();

        // 2×(NH4)3RhCl6 + 3H2 -> 2Rh + 12HCl + 6NH3 (2 соли для целочисл. H2)
        BLAST_RECIPES.recipeBuilder()
                .input(dust, ammonium_hexachlororhodate, 2)
                .fluidInputs(Hydrogen.getFluid(3000))
                .output(dust, rhodium_sponge, 2)
                .fluidOutputs(HydrochloricAcid.getFluid(12000), Ammonia.getFluid(6000))
                .blastFurnaceTemp(1500)
                .duration(350).EUt(VA[IV]).buildAndRegister();

        // (NH4)2RuCl6 + 2H2 -> Ru + 6HCl + 2NH3
        BLAST_RECIPES.recipeBuilder()
                .input(dust, ammonium_hexachlororuthenate, 1)
                .fluidInputs(Hydrogen.getFluid(2000))
                .output(dust, ruthenium_sponge, 1)
                .fluidOutputs(HydrochloricAcid.getFluid(6000), Ammonia.getFluid(2000))
                .blastFurnaceTemp(1500)
                .duration(350).EUt(VA[IV]).buildAndRegister();

        // Na2OsO4 + 3H2 -> Os + 2NaOH + 2H2O
        BLAST_RECIPES.recipeBuilder()
                .input(dust, sodium_osmate, 1)
                .fluidInputs(Hydrogen.getFluid(3000))
                .output(dust, osmium_sponge, 1)
                .output(dust, SodiumHydroxide, 2)
                .fluidOutputs(Water.getFluid(2000))
                .blastFurnaceTemp(1700)
                .duration(400).EUt(VA[IV]).buildAndRegister();

        // ============================================================
        // ШАГ 5: HIP-СПЕКАНИЕ ГУБОК В СЛИТКИ (HOT ISOSTATIC FURNACE)
        // ============================================================
        // Pt: mp 1768°C, HIP 1800°C → ingotHot
        HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(dust, platinum_sponge, 1)
                .fluidInputs(Argon.getFluid(400))
                .output(ingot, Platinum, 1)
                .fluidOutputs(DirtyArgon.getFluid(350))
                .pressure(150)
                .temperature(3200)
                .quality(10)
                .duration(400).EUt(VA[IV]).buildAndRegister();

        // Pd: mp 1555°C, HIP 1650°C → ingotHot
        HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(dust, palladium_sponge, 1)
                .fluidInputs(Argon.getFluid(400))
                .output(ingotHot, Palladium, 1)
                .fluidOutputs(DirtyArgon.getFluid(350))
                .pressure(150)
                .temperature(1650)
                .quality(10)
                .duration(400).EUt(VA[EV]).buildAndRegister();

        // Ru: mp 2334°C, HIP 2450°C → ingotHot (при наличии ingot-формы у Ruthenium)
        HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(dust, ruthenium_sponge, 1)
                .fluidInputs(Argon.getFluid(400))
                .output(ingotHot, Ruthenium, 1)
                .fluidOutputs(DirtyArgon.getFluid(350))
                .pressure(250)
                .temperature(2450)
                .quality(10)
                .duration(450).EUt(VA[IV]).buildAndRegister();

        // Ir: mp 2446°C, HIP 2600°C → ingotHot
        HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(dust, iridium_sponge, 1)
                .fluidInputs(Argon.getFluid(500))
                .output(ingotHot, Iridium, 1)
                .fluidOutputs(DirtyArgon.getFluid(450))
                .pressure(250)
                .temperature(2600)
                .quality(95)
                .duration(500).EUt(VA[IV]).buildAndRegister();

        // Rh: mp 1964°C, HIP 2200°C → ingotHot
        HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(dust, rhodium_sponge, 1)
                .fluidInputs(Argon.getFluid(400))
                .output(ingotHot, Rhodium, 1)
                .fluidOutputs(DirtyArgon.getFluid(350))
                .pressure(200)
                .temperature(2200)
                .quality(20)
                .duration(450).EUt(VA[IV]).buildAndRegister();

        // Os: mp 3033°C, HIP 3100°C → ingotHot
        HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(dust, osmium_sponge, 1)
                .fluidInputs(Argon.getFluid(600))
                .output(ingotHot, Osmium, 1)
                .fluidOutputs(DirtyArgon.getFluid(500))
                .pressure(300)
                .temperature(3100)
                .quality(20)
                .duration(600).EUt(VA[IV]).buildAndRegister();

        // ============================================================
        // ШАГ 6: ЗАМЫКАНИЕ КОНТУРОВ (АРГОН, NiSO4)
        // ============================================================
        DISTILLATION_RECIPES.recipeBuilder()
                .fluidInputs(DirtyArgon.getFluid(1000))
                .fluidOutputs(Argon.getFluid(900))
                .chancedOutput(dustTiny, Ash, 1, 2500, 0)
                .duration(200).EUt(VA[HV]).buildAndRegister();

        // NiSO4 + H2O -> Ni + H2SO4 + 1/2 O2 (O2 = 500 mB на 1000 mB NiSO4)
        ELECTROLYZER_RECIPES.recipeBuilder()
                .fluidInputs(NickelSulfate.getFluid(1000), Water.getFluid(1000))
                .output(dust, Nickel, 1)
                .fluidOutputs(SulfuricAcid.getFluid(1000), Oxygen.getFluid(500))
                .duration(200).EUt(VA[IV]).buildAndRegister();

        // Переработка остаточного PalladiumRaw в раствор палладия
        CHEMICAL_RECIPES.recipeBuilder()
                .input(dust, PalladiumRaw, 4)
                .fluidInputs(HydrochloricAcid.getFluid(2000), Chlorine.getFluid(1000))
                .fluidOutputs(palladium_enriched_solution.getFluid(2000))
                .duration(300).EUt(VA[EV]).buildAndRegister();

        // Прямой синтез хлорида аммония: NH3 + HCl -> NH4Cl
        LARGE_CHEMICAL_RECIPES.recipeBuilder()
                .fluidInputs(Ammonia.getFluid(1000), HydrochloricAcid.getFluid(1000))
                .circuitMeta(1)
                .output(dust, AmmoniumChloride, 6)
                .duration(100).EUt(VA[MV]).buildAndRegister();
    }
}
