package ricky.ceu.gtvoidtech.recipes.chainRecipes;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.material.Materials.Polybenzimidazole;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;
import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

import gregtech.api.recipes.RecipeMaps;
import gregtech.common.items.MetaItems;

public class chainBouleAndWafer {

    public static void init() {
        // ============= Тетрахлорид кремния (простой путь) =============
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[MV])
                .input(dust, Silicon, 1)
                .fluidInputs(Chlorine.getFluid(4000))
                .circuitMeta(1)
                .fluidOutputs(SiliconTetrachloride.getFluid(1000))
                .buildAndRegister();

        // ============= Силан (2 пути) =============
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

        // ============= Карбид кремния (CVD из силана) =============
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[HV])
                .fluidInputs(Silane.getFluid(1000))
                .fluidInputs(Methane.getFluid(1000))
                .circuitMeta(1)
                .output(dust, SiliconCarbide, 2)
                .fluidOutputs(Hydrogen.getFluid(8000))
                .buildAndRegister();

        // ============= Оксид алюминия (окисление) =============
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(100).EUt(VA[LV])
                .input(dust, Aluminium, 2)
                .fluidInputs(Oxygen.getFluid(3000))
                .circuitMeta(1)
                .output(dust, Aluminum_oxide, 5)
                .buildAndRegister();

        // ============= Оксид графена и восстановление в Графен =============
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(160).EUt(VA[HV])
                .input(dust, Graphite, 2)
                .fluidInputs(NitrationMixture.getFluid(2000))
                .circuitMeta(1)
                .output(dust, GrapheneOxide, 2) // Проверьте точное имя переменной оксида графена!
                .fluidOutputs(DilutedSulfuricAcid.getFluid(1000))
                .buildAndRegister();

        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[HV])
                .input(dust, GrapheneOxide, 1)
                .fluidInputs(Hydrogen.getFluid(2000))
                .circuitMeta(1)
                .output(dust, Graphene, 1)
                .fluidOutputs(Water.getFluid(1000))
                .buildAndRegister();

        // ============= Нитрид галлия (через триметилгаллий) =============
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(160).EUt(VA[HV])
                .input(dust, Gallium, 1)
                .fluidInputs(Chloromethane.getFluid(3000))
                .circuitMeta(1)
                .fluidOutputs(Trimethylgallium.getFluid(1000))
                .fluidOutputs(Chlorine.getFluid(3000))
                .buildAndRegister();

        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(140).EUt(VA[EV])
                .fluidInputs(Trimethylgallium.getFluid(1000))
                .fluidInputs(Ammonia.getFluid(1000))
                .circuitMeta(1)
                .output(dust, GalliumNitride, 2)
                .fluidOutputs(Methane.getFluid(3000))
                .buildAndRegister();

        // ============= Прямой синтез Нитрида Галлия =============
        RecipeMaps.BLAST_RECIPES.recipeBuilder()
                .duration(200).EUt(VA[HV])
                .blastFurnaceTemp(1200)
                .input(dust, Gallium, 2)
                .fluidInputs(Ammonia.getFluid(2000))
                .output(dust, GalliumNitride, 4)
                .fluidOutputs(Hydrogen.getFluid(6000))
                .buildAndRegister();

        // ============= Выращивание були Нитрида Галлия =============
        RecipeMaps.BLAST_RECIPES.recipeBuilder()
                .duration(800).EUt(VA[EV])
                .blastFurnaceTemp(2600)
                .input(dust, GalliumNitride, 16)
                .input(dust, SiliconCarbide, 1)
                .fluidInputs(Nitrogen.getFluid(4000))
                .output(GALLIUM_NITRIDE_BOULE)
                .buildAndRegister();

        // ============= Нарезка були GaN на 16 пластин =============
        RecipeMaps.CUTTER_RECIPES.recipeBuilder()
                .duration(400).EUt(VA[HV])
                .input(GALLIUM_NITRIDE_BOULE)
                .output(GALLIUM_NITRIDE_WAFER, 16)
                .buildAndRegister();

        // ============= Лазерная гравировка квантово-туннельной пластины =============
        RecipeMaps.LASER_ENGRAVER_RECIPES.recipeBuilder()
                .duration(200).EUt(VA[IV])
                .input(GALLIUM_NITRIDE_WAFER)
                .notConsumable(lens, GalliumNitride)
                .output(QUANTUM_TUNNEL_WAFER)
                .buildAndRegister();

        // ============= Нарезка пластины на 8 чипов =============
        RecipeMaps.CUTTER_RECIPES.recipeBuilder()
                .duration(300).EUt(VA[IV])
                .input(QUANTUM_TUNNEL_WAFER)
                .output(QUANTUM_TUNNEL_CHIP, 8)
                .buildAndRegister();

        // ============= Линейка UHV микросхем (все через Assembly Line + Data Orb) =============

        // 1. UHV Процессор (сканируется из Wetware Mainframe)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .duration(400).EUt(VA[UV])
                .input(MetaItems.WETWARE_CIRCUIT_BOARD)
                .input(QUANTUM_TUNNEL_CHIP, 2)
                .input(QUANTUM_TONNEL_SMD_TRANSISTOR, 8)
                .input(QUANTUM_TONNEL_SMD_CAPACITOR, 8)
                .input(QUANTUM_TONNEL_SMD_DIODE, 8)
                .input(QUANTUM_TONNEL_SMD_RESISTOR, 8)
                .input(wireFine, YttriumBariumCuprate, 16)
                .fluidInputs(SolderingAlloy.getFluid(288))
                .fluidInputs(Polybenzimidazole.getFluid(288))
                .output(UHV_CIRCUIT_PROCESSOR, 2)
                .stationResearch(b -> b
                        .researchStack(MetaItems.WETWARE_MAINFRAME_UHV.getStackForm())
                        .CWUt(64, 64000)
                        .EUt(VA[UV]))
                .buildAndRegister();

        // 2. UHV Нано-сборка (сканируется из UHV Процессора)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .duration(500).EUt(VA[UV])
                .input(MetaItems.WETWARE_CIRCUIT_BOARD)
                .input(UHV_CIRCUIT_PROCESSOR, 2)
                .input(QUANTUM_TONNEL_SMD_INDUCTOR, 12)
                .input(QUANTUM_TONNEL_SMD_CAPACITOR, 16)
                .input(QUANTUM_TONNEL_SMD_TRANSISTOR, 12)
                .input(MetaItems.RANDOM_ACCESS_MEMORY, 24)
                .input(wireFine, YttriumBariumCuprate, 24)
                .fluidInputs(SolderingAlloy.getFluid(576))
                .fluidInputs(Polybenzimidazole.getFluid(576))
                .output(UHV_CIRCUIT_NANO_ASSEMBLY, 2)
                .stationResearch(b -> b
                        .researchStack(UHV_CIRCUIT_PROCESSOR.getStackForm())
                        .CWUt(96, 96000)
                        .EUt(VA[UV]))
                .buildAndRegister();

        // 3. UHV Нано-компьютер (сканируется из UHV Нано-сборки)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .duration(600).EUt(VA[UV])
                .input(MetaItems.WETWARE_CIRCUIT_BOARD)
                .input(UHV_CIRCUIT_NANO_ASSEMBLY, 2)
                .input(QUANTUM_TONNEL_SMD_DIODE, 24)
                .input(QUANTUM_TONNEL_SMD_RESISTOR, 24)
                .input(QUANTUM_TONNEL_SMD_INDUCTOR, 16)
                .input(MetaItems.NOR_MEMORY_CHIP, 32)
                .input(wireFine, Europium, 24)
                .fluidInputs(SolderingAlloy.getFluid(864))
                .fluidInputs(Polybenzimidazole.getFluid(864))
                .output(UHV_CIRCUIT_NANO_COMPUTER, 1)
                .stationResearch(b -> b
                        .researchStack(UHV_CIRCUIT_NANO_ASSEMBLY.getStackForm())
                        .CWUt(96, 128000)
                        .EUt(VA[UV]))
                .buildAndRegister();

        // 4. UHV Мейнфрейм (сканируется из UHV Нано-компьютера)
        RecipeMaps.ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .duration(800).EUt(VA[UV])
                .input(frameGt, HSLA_Steel, 2)
                .input(UHV_CIRCUIT_NANO_COMPUTER, 2)
                .input(QUANTUM_TONNEL_SMD_DIODE, 32)
                .input(QUANTUM_TONNEL_SMD_CAPACITOR, 32)
                .input(QUANTUM_TONNEL_SMD_TRANSISTOR, 32)
                .input(QUANTUM_TONNEL_SMD_RESISTOR, 32)
                .input(QUANTUM_TONNEL_SMD_INDUCTOR, 32)
                .input(foil, Graphene, 16)
                .input(wireGtDouble, YttriumBariumCuprate, 16)
                .input(plate, SiliconCarbide, 8)
                .fluidInputs(SolderingAlloy.getFluid(1440))
                .fluidInputs(Polybenzimidazole.getFluid(1152))
                .output(UHV_CIRCUIT_MAINFRAME)
                .stationResearch(b -> b
                        .researchStack(UHV_CIRCUIT_NANO_COMPUTER.getStackForm())
                        .CWUt(96, 192000)
                        .EUt(VA[UV]))
                .buildAndRegister();
    }
}
