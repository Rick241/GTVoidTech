package ricky.ceu.gtvoidtech.api.util;

import gregtech.api.items.metaitem.stats.IItemBehaviour;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextFormatting;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CircuitImprintHelper implements IItemBehaviour {
    public static final String IMPRINT_KEY = "ImprintedCircuit";

    public static ItemStack setImprintedCircuit(@NotNull ItemStack targetStack, @NotNull ItemStack circuit){
        NBTTagCompound tag = targetStack.getTagCompound();
        if(tag == null){
            tag = new NBTTagCompound();
            targetStack.setTagCompound(tag);
        }

        ItemStack copy = circuit.copy();
        copy.setCount(1);
        tag.setTag(IMPRINT_KEY, copy.writeToNBT(new NBTTagCompound()));
        return targetStack;
    }

    public static @NotNull ItemStack getImprintedCircuit(@NotNull ItemStack stack){
        if(stack.isEmpty() || !stack.hasTagCompound()) return ItemStack.EMPTY;
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey(IMPRINT_KEY))return ItemStack.EMPTY;
        return new ItemStack(tag.getCompoundTag(IMPRINT_KEY));
    }

    public static boolean matchesCircuit(@NotNull ItemStack imprintStack, @NotNull ItemStack outputCircuit){
        ItemStack imprinted = getImprintedCircuit(imprintStack);
        if(imprinted.isEmpty() || outputCircuit.isEmpty())return false;
        return ItemStack.areItemStackTagsEqual(imprinted, outputCircuit);
    }

    @Override
    public void addInformation(ItemStack itemStack, List<String> lines){
        ItemStack imprinted = getImprintedCircuit(itemStack);
        if(!imprinted.isEmpty()){
            lines.add(TextFormatting.AQUA + I18n.format("gtvoidtech/item.imprinted.circuit", imprinted.getDisplayName()));
        }
        else{
            lines.add(TextFormatting.GRAY + I18n.format("gtvoidtech.item.imprint.empty"));
        }
    }
}
