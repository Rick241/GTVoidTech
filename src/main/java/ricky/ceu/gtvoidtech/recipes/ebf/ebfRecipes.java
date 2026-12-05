package ricky.ceu.gtvoidtech.recipes.ebf;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;
import static ricky.ceu.gtvoidtech.common.block.VTMetaBlocks.LARGE_MULTIBLOCK_CASING;

import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.RecipeMaps;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;

public class ebfRecipes {

    public static void init() {
        // =============Карбид кремния============
        RecipeMaps.BLAST_RECIPES.recipeBuilder()
                .duration(160).EUt(VA[HV])
                .blastFurnaceTemp(1800)
                .input(dust, Silicon, 1)
                .input(dust, Carbon, 1)
                .circuitMeta(1)
                .output(dust, SiliconCarbide, 2)
                .buildAndRegister();

        // =============Тетрахлорид кремния============
        RecipeMaps.BLAST_RECIPES.recipeBuilder()
                .duration(200).EUt(VA[MV])
                .blastFurnaceTemp(1300)
                .input(dust, SiliconDioxide, 3)
                .input(dust, Carbon, 2)
                .fluidInputs(Chlorine.getFluid(4000))
                .output(dust, Ash, 1)
                .fluidOutputs(SiliconTetrachloride.getFluid(1000))
                .buildAndRegister();

        RecipeMaps.BLAST_RECIPES.recipeBuilder()
                .duration(200).EUt(VA[MV])
                .blastFurnaceTemp(1200)
                .input(dust, Bauxite, 14)
                .output(dust, Aluminum_oxide, 5)
                .fluidOutputs(Steam.getFluid(3000))
                .buildAndRegister();

        RecipeMaps.BLAST_RECIPES.recipeBuilder()
                .duration(100).EUt(VA[EV])
                .blastFurnaceTemp(1600)
                .input(dust, GrapheneOxide, 4)
                .fluidInputs(Argon.getFluid(500))
                .output(dust, Graphene, 4)
                .fluidOutputs(CarbonDioxide.getFluid(1000)) // В EBF строго 1 выходная жидкость!
                .buildAndRegister();

        // =============Нитрид галлия============
        RecipeMaps.BLAST_RECIPES.recipeBuilder()
                .duration(200).EUt(VA[HV])
                .blastFurnaceTemp(1200)
                .input(dust, Gallium, 2)
                .fluidInputs(Ammonia.getFluid(2000))
                .output(dust, GalliumNitride, 4) // 2 моля GaN (4 пыли)
                .fluidOutputs(Hydrogen.getFluid(6000)) // В EBF ровно 1 выходная жидкость — всё по лимитам!
                .buildAndRegister();

        /*
         * // 16 пыли Нитрида галлия + 1 пыль Карбида кремния (затравка) + Азот -> 1 Буля GaN
         * RecipeMaps.BLAST_RECIPES.recipeBuilder()
         * .duration(800).EUt(VA[EV])
         * .blastFurnaceTemp(2400)
         * .input(dust, GalliumNitride, 16)
         * .input(dust, SiliconCarbide, 1) // Затравка SiC для эпитаксии
         * .fluidInputs(Nitrogen.getFluid(4000))
         * .output(GAN_BOULE) // Ваш предмет були
         * .buildAndRegister();
         */

    }
}
