package ricky.ceu.gtvoidtech.integration.jei;

import net.minecraft.item.ItemStack;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.VanillaTypes;

import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

import java.util.ArrayList;
import java.util.List;

@JEIPlugin
public class VTJEIPlugin implements IModPlugin {



    @Override
    public void register(IModRegistry registry) {

        List<ItemStack> inputHatches = new ArrayList<>();
        for(int i = 0; i < VTMetaTileEntities.QUBIT_INPUT_HATCH.length; i++){
            if(VTMetaTileEntities.QUBIT_INPUT_HATCH[i] != null){
                inputHatches.add(VTMetaTileEntities.QUBIT_INPUT_HATCH[i].getStackForm());
            }
        }

        registry.addIngredientInfo(inputHatches, VanillaTypes.ITEM, "gtvoidtech.jei.qubit_input.hatch.desc");

        registry.addIngredientInfo(
                VTMetaTileEntities.QUANTUM_COMPUTER.getStackForm(),
                VanillaTypes.ITEM,
                "gtvoidtech.jei.quantum_computer.desc"
        );

        registry.addIngredientInfo(
                new ItemStack(VTMetaBlocks.QUBIT_PIPE_BASIC),
                VanillaTypes.ITEM,
                "gtvoidtech.jei.qubit_pipe_basic"
        );
    }
}
