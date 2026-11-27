package ricky.ceu.gtvoidtech.recipes.casingsRecipes;

import gregtech.api.items.metaitem.MetaItem;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;
import scala.swing.MainFrame;

import static gregtech.api.GTValues.VA;
import static gregtech.api.GTValues.ZPM;
import static gregtech.api.recipes.RecipeMaps.ASSEMBLER_RECIPES;
import static gregtech.api.recipes.RecipeMaps.ASSEMBLY_LINE_RECIPES;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.*;
import static gregtech.loaders.recipe.CraftingComponent.SENSOR;

public class CasingRecipes {
    public static void init() {
        bedrockCrusherCasing();
        bedrockCrusherController();
    }

    private static void bedrockCrusherCasing() {
        ASSEMBLER_RECIPES.recipeBuilder()
                .input(OrePrefix.screw, NaquadahAlloy, 60)
                .input(stickLong, NaquadahAlloy, 4)
                .input(plate, Graphene, 6)
                .input(OrePrefix.frameGt, NaquadahAlloy)
                .outputs(VTMetaBlocks.LARGE_MULTIBLOCK_CASING.getItemVariant(
                        VTBlockLargeMultiblockCasing.CasingType.BEDROCK_CRUSHER_CASING))
                .EUt(VA[ZPM]).duration(150)
                .buildAndRegister();
    }
    private static void bedrockCrusherController() {
        ASSEMBLY_LINE_RECIPES.recipeBuilder()
                .input(circuit, MarkerMaterials.Tier.ZPM, 4)
                .input(cableGtSingle, NaquadahAlloy, 16)
                .input(SENSOR_ZPM, 4)
                .input(ELECTRIC_MOTOR_ZPM, 2)
                .input(ROBOT_ARM_ZPM)
                .input(OrePrefix.frameGt, NaquadahAlloy)
                .input(plate, Graphene, 6)
                .input(OrePrefix.screw, NaquadahAlloy, 64)
                .output(VTMetaTileEntities.BEDROCK_CRUSHER)
                .scannerResearch(b -> b
                        .researchStack(OreDictUnifier.get(OrePrefix.dust, Materials.Obsidian)))
                .EUt(VA[ZPM]).duration(1500)
                .buildAndRegister();
    }
}
