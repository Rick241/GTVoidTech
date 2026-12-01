package ricky.ceu.gtvoidtech.recipes.chainRecipes;

import gregtech.api.recipes.RecipeMaps;
import gregtech.common.items.MetaItems;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;
import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.*;

public class chainQuantTonnelSMDTransistor {

    public static void init() {
        // 1. Нитрид алюминия (Al + N -> AlN)
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(140).EUt(VA[HV])
                .input(dust, Aluminium, 1)
                .fluidInputs(Nitrogen.getFluid(1000))
                .circuitMeta(1)
                .output(dust, AluminiumNitride, 2)
                .buildAndRegister();

        // 2. Пентоксид тантала (2 Ta + 5 O -> Ta2O5)
        RecipeMaps.CHEMICAL_RECIPES.recipeBuilder()
                .duration(160).EUt(VA[HV])
                .input(dust, Tantalum, 2)
                .fluidInputs(Oxygen.getFluid(5000))
                .circuitMeta(1)
                .output(dust, TantalumPentoxide, 7)
                .buildAndRegister();

        // 3. Смешивание пыли Пермендюра (10 Fe + 10 Co + 1 V -> 21 Permendur)
        RecipeMaps.MIXER_RECIPES.recipeBuilder()
                .duration(200).EUt(VA[HV])
                .input(dust, Iron, 10)
                .input(dust, Cobalt, 10)
                .input(dust, Vanadium, 1)
                .circuitMeta(3)
                .output(dust, Permendur, 21)
                .buildAndRegister();

        // 4. Легирование карбида кремния бором (SiC + маленькая кучка Бора)
        RecipeMaps.MIXER_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[HV])
                .input(dust, SiliconCarbide, 1)
                .input(dustTiny, Boron, 1)
                .circuitMeta(1)
                .output(dust, BoronDopedSiliconCarbide, 1)
                .buildAndRegister();

        // ============= Насыщенные рецепты SMD на LuV (4-5 компонентов + PEEK) =============

        // 1. Высокоомный термостойкий резистор (как на вашем скриншоте!)
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[LuV])
                .input(plate, AluminiumNitride, 1)      // Керамическая теплоотводящая подложка
                .input(dust, Platinum, 4)               // Резистивный слой
                .input(foil, HSLA_Steel, 2)             // Контактные площадки
                .input(wireFine, Trinium, 8)            // Выводы из Триния
                .fluidInputs(PolyetherEtherKetone.getFluid(144))
                .output(QUANTUM_TONNEL_SMD_RESISTOR, 16)
                .buildAndRegister();

        // 2. Квантово-туннельный транзистор (QTT)
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[LuV])
                .input(plate, GalliumNitride, 1)        // Полупроводниковая база GaN
                .input(foil, Graphene, 1)               // Графеновый затвор
                .input(dust, GrapheneOxide, 1)          // Изолирующий нано-слой
                .input(wireFine, Trinium, 8)            // Выводы из Триния
                .fluidInputs(PolyetherEtherKetone.getFluid(144))
                .output(QUANTUM_TONNEL_SMD_TRANSISTOR, 16)
                .buildAndRegister();

        // 3. Квантово-туннельный диод
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[LuV])
                .input(dust, BoronDopedSiliconCarbide, 1) // Легированный бором SiC (p-слой)
                .input(dust, GalliumNitride, 1)           // Нитрид галлия (n-слой)
                .input(foil, Platinum, 2)                 // Барьерный контакт
                .input(wireFine, Trinium, 4)              // Выводы из Триния
                .fluidInputs(PolyetherEtherKetone.getFluid(144))
                .output(QUANTUM_TONNEL_SMD_DIODE, 16)
                .buildAndRegister();

        // 4. Квантово-туннельный конденсатор
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[LuV])
                .input(foil, Trinium, 2)                // Обкладки из Триния
                .input(dust, TantalumPentoxide, 1)      // Диэлектрик Ta2O5
                .input(foil, Graphene, 1)               // Токосъемный слой графена
                .input(wireFine, Platinum, 4)           // Контактные выводы
                .fluidInputs(PolyetherEtherKetone.getFluid(144))
                .output(QUANTUM_TONNEL_SMD_CAPACITOR, 16)
                .buildAndRegister();

        // 5. Квантово-туннельный индуктор
        RecipeMaps.ASSEMBLER_RECIPES.recipeBuilder()
                .duration(120).EUt(VA[LuV])
                .input(ring, Permendur, 1)              // Магнитный сердечник из Пермендюра
                .input(plate, AluminiumNitride, 1)      // Изолирующая подложка
                .input(wireFine, Trinium, 8)            // Обмотка из Триния
                .input(foil, HSLA_Steel, 2)             // Магнитный экран
                .fluidInputs(PolyetherEtherKetone.getFluid(144))
                .output(QUANTUM_TONNEL_SMD_INDUCTOR, 16)
                .buildAndRegister();
    }
}
