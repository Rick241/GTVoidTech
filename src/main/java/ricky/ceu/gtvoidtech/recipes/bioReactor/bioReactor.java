package ricky.ceu.gtvoidtech.recipes.bioReactor;

import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.ASSEMBLER_RECIPES;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;

public class bioReactor {
    public static void init() {
        // Bio Reactor Casing (тёмная обшивка со скриншотов 3-4)
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(plate, Polytetrafluoroethylene, 4)
                .input(screw, Dubnium, 4)
                .input(frameGt, HSSS, 1)
                .circuitMeta(6)
                .fluidInputs(Polytetrafluoroethylene.getFluid(288))
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING
                        .getItemVariant(VTBlockLargeMultiblockCasing.CasingType.BIO_REACTOR_CASING, 2))
                .duration(150).EUt(VA[ZPM]).buildAndRegister();

    }
}
