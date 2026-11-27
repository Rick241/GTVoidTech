package ricky.ceu.gtvoidtech.api.recipes.multiblock;

import static gregtech.api.GTValues.*;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.jetbrains.annotations.NotNull;

import gregtech.api.recipes.RecipeBuilder;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.block.blocks.VTBlockLargeMultiblockCasing;
import ricky.ceu.gtvoidtech.common.metatileentities.machines.VTHotIsostaticFurnace;

public class VTHotIsostaticFurnaceRecipes<R extends RecipeBuilder<R>> extends RecipeMap<R> {

    public VTHotIsostaticFurnaceRecipes(@NotNull String unlocalizedName, int maxInputs, boolean modifyItemInputs,
                                        int maxOutputs, boolean modifyItemOutputs, int maxFluidInputs,
                                        boolean modifyFluidInputs, int maxFluidOutputs, boolean modifyFluidOutputs,
                                        @NotNull R defaultRecipeBuilder, boolean isHidden) {
        super(unlocalizedName, maxInputs, modifyItemInputs, maxOutputs, modifyItemOutputs, maxFluidInputs,
                modifyFluidInputs, maxFluidOutputs, modifyFluidOutputs, defaultRecipeBuilder, isHidden);
    }

    /** Создаёт ItemStack обшивки по типу (без getItem) */
    private static ItemStack casingStack(VTBlockLargeMultiblockCasing.CasingType type) {
        var block = VTMetaBlocks.LARGE_MULTIBLOCK_CASING;
        int meta = block.getMetaFromState(block.getState(type));
        return new ItemStack(block, 1, meta);
    }

    public static void init() {
        // Пример 1: обработка пыли. Требует Pressure 100% и Purity 100%
        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .input(OrePrefix.dust, Materials.Iron, 4)
                .output(OrePrefix.ingot, Materials.Steel, 4)
                .Pressure(VTHotIsostaticFurnace.MAX_PRESSURE)
                .Quality(100)
                .duration(200)
                .EUt(VA[EV])
                .buildAndRegister();

        // Пример 2: улучшение обшивки (Maraging Steel Casing) с качеством
        ItemStack casingIn = casingStack(VTBlockLargeMultiblockCasing.CasingType.MARAGING_STEEL);
        ItemStack casingOut = casingIn.copy();
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("Quality", 100);
        casingOut.setTagCompound(nbt);

        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputs(casingIn)
                .outputs(casingOut)
                .Pressure(VTHotIsostaticFurnace.MAX_PRESSURE)
                .Quality(100)
                .duration(400)
                .EUt(VA[IV])
                .buildAndRegister();

        // Пример 3: другая обшивка с качеством 80
        ItemStack hslaIn = casingStack(VTBlockLargeMultiblockCasing.CasingType.HSLA_STEEL_CASING);
        ItemStack hslaOut = hslaIn.copy();
        NBTTagCompound nbt2 = new NBTTagCompound();
        nbt2.setInteger("Quality", 80);
        hslaOut.setTagCompound(nbt2);

        VTRecipeMaps.HOT_ISOSTATIC_FURNACE.recipeBuilder()
                .inputs(hslaIn)
                .outputs(hslaOut)
                .Pressure(VTHotIsostaticFurnace.MAX_PRESSURE)
                .Quality(80)
                .duration(300)
                .EUt(VA[HV])
                .buildAndRegister();
    }
}
