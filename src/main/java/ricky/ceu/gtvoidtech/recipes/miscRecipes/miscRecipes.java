package ricky.ceu.gtvoidtech.recipes.miscRecipes;

import gregtech.api.recipes.RecipeMaps;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.common.blocks.BlockGlassCasing;
import gregtech.common.blocks.MetaBlocks;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockGlassCasing;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.common.items.MetaItems.GRAVI_STAR;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.Adamantium;
import static ricky.ceu.gtvoidtech.common.item.VTMetaItems.UNSTABLE_STAR;

public class miscRecipes {
    public static void init() {
        // Osmiridium Reinforced Glass (Fluid Solidifier)
        FLUID_SOLIDFICATION_RECIPES.recipeBuilder()
                .inputs(MetaBlocks.TRANSPARENT_CASING.getItemVariant(BlockGlassCasing.CasingType.LAMINATED_GLASS))
                .fluidInputs(Osmiridium.getFluid(144))
                .outputs(VTMetaBlocks.VT_GLASS_CASING
                        .getItemVariant(VTBlockGlassCasing.CasingType.OSMIRIDIUM_REINFORCED_GLASS))
                .duration(400).EUt(VA[LuV]).buildAndRegister();


        // Синтез Дубния (Am-243 + Ne-22 -> Db) в Термоядерном реакторе (Fusion Reactor Mk I / Mk II)
        FUSION_RECIPES.recipeBuilder()
                .fluidInputs(Americium.getFluid(144))
                .fluidInputs(Neon.getFluid(1000))
                .fluidOutputs(Dubnium.getFluid(144))
                .duration(128)
                .EUt(VA[LuV])
                .EUToStart(300_000_000L) // 300M EU (доступно во втором или продвинутом первом реакторе)
                .buildAndRegister();
        // 1. Синтез Сиборгия (Cm-248 + Ne-22 -> Sg-266) — Fusion Reactor Mk II / Mk III
        FUSION_RECIPES.recipeBuilder()
                .fluidInputs(Curium.getFluid(144))
                .fluidInputs(Neon.getFluid(1000))
                .fluidOutputs(Seaborgium.getFluid(144))
                .duration(160)
                .EUt(VA[UV])
                .EUToStart(480_000_000L) // 480M EU
                .buildAndRegister();

        // 2. Синтез Адамантия (Neutronium + Tritanium -> Adamantium) — Fusion Reactor Mk III
        FUSION_RECIPES.recipeBuilder()
                .fluidInputs(Neutronium.getFluid(144))
                .fluidInputs(Tritanium.getFluid(144))
                .fluidOutputs(Adamantium.getFluid(144))
                .duration(200)
                .EUt(VA[UHV])
                .EUToStart(640_000_000L) // 640M EU (Fusion Mk III)
                .buildAndRegister();

        // Выращивание Нестабильной звезды (Unstable Star) в Автоклаве
        AUTOCLAVE_RECIPES.recipeBuilder()
                .input(GRAVI_STAR, 1)
                .fluidInputs(Neutronium.getFluid(288))
                .output(UNSTABLE_STAR, 1)
                .duration(480)
                .EUt(VA[UV])
                .buildAndRegister();
    }
}
