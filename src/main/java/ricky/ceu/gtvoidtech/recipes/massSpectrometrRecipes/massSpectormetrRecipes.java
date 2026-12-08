package ricky.ceu.gtvoidtech.recipes.massSpectrometrRecipes;

import net.minecraft.item.ItemStack;

import gregtech.api.GTValues;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.api.util.AssemblyLineManager;
import gregtech.common.items.MetaItems;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;

public class massSpectormetrRecipes {

    public static final String VOID_ETHER_RESEARCH_ID = "gtvoidtech:void_ether_analysis";

    public static ItemStack getAnalyzedVoidEtherOrb() {
        ItemStack orb = MetaItems.TOOL_DATA_ORB.getStackForm();
        net.minecraft.nbt.NBTTagCompound tag = orb.getTagCompound();
        if (tag == null) {
            tag = new net.minecraft.nbt.NBTTagCompound();
            orb.setTagCompound(tag);
        }
        AssemblyLineManager.writeResearchToNBT(tag, VOID_ETHER_RESEARCH_ID);
        return orb;
    }

    public static void init() {
        VTRecipeMaps.MASS_SPECTROMETER_RECIPES.recipeBuilder()
                .input(OrePrefix.dust, VTMaterials.Unknown, 1)
                .inputs(MetaItems.TOOL_DATA_ORB.getStackForm())
                .fluidInputs(Materials.Argon.getPlasma(250))
                .output(OrePrefix.dust, VTMaterials.Vd, 1)
                .outputs(getAnalyzedVoidEtherOrb())
                .CWUt(450)
                .totalCWU(450 * 600)
                .EUt(GTValues.VA[GTValues.UV])
                .buildAndRegister();
    }
}
