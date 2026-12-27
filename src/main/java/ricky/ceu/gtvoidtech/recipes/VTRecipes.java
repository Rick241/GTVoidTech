package ricky.ceu.gtvoidtech.recipes;

import ricky.ceu.gtvoidtech.loaders.recipe.CircuitAssemblyLineRecipes;
import ricky.ceu.gtvoidtech.loaders.recipe.VTHIFRecipes;
import ricky.ceu.gtvoidtech.recipes.alloyblast.alloyBlastRecipes;
import ricky.ceu.gtvoidtech.recipes.annihilationRecipes.AnnihilationRecipes;
import ricky.ceu.gtvoidtech.recipes.assemblerRecipes.assemblerRecipes;
import ricky.ceu.gtvoidtech.recipes.assemblyRecipes.QuantumComputerRecipes;
import ricky.ceu.gtvoidtech.recipes.assemblyRecipes.assemblyLineRecipes;
import ricky.ceu.gtvoidtech.recipes.autoclaveRecipes.autoclaveRecipes;
import ricky.ceu.gtvoidtech.recipes.bioReactor.bioReactor;
import ricky.ceu.gtvoidtech.recipes.casingsRecipes.CasingRecipes;
import ricky.ceu.gtvoidtech.recipes.centrifugeRecipes.centrifugeRecipes;
import ricky.ceu.gtvoidtech.recipes.chainRecipes.*;
import ricky.ceu.gtvoidtech.recipes.chemicalPlantRecipes.chemicalPlantRecipes;
import ricky.ceu.gtvoidtech.recipes.chemicalRecipes.lcrRecipes;
import ricky.ceu.gtvoidtech.recipes.chemicalRecipes.singleChemReactorRecipes;
import ricky.ceu.gtvoidtech.recipes.ebf.ebfRecipes;
import ricky.ceu.gtvoidtech.recipes.massSpectrometrRecipes.massSpectormetrRecipes;
import ricky.ceu.gtvoidtech.recipes.miscRecipes.miscRecipes;
import ricky.ceu.gtvoidtech.recipes.mixer.mixerRecipes;
import ricky.ceu.gtvoidtech.recipes.simpleTileEntityRecipes.simpleTileEntityRecipe;
import ricky.ceu.gtvoidtech.recipes.singleMachinesRecipes.UHVSingleMachineRecipes;

public class VTRecipes {

    public static void init() {
        alloyBlastRecipes.init();
        CasingRecipes.init();
        chainBedrockRecipe.init();
        chainQuantTonnelSMDTransistor.init();
        mixerRecipes.init();
        ebfRecipes.init();
        singleChemReactorRecipes.init();
        lcrRecipes.init();
        autoclaveRecipes.init();
        chainBouleAndWafer.init();
        chainPEEK.init();
        simpleTileEntityRecipe.init();
        VTHIFRecipes.init();
        assemblyLineRecipes.init();
        assemblerRecipes.init();
        massSpectormetrRecipes.init();
        centrifugeRecipes.init();
        chemicalPlantRecipes.init();
        chainPlatLine.init();
        chainUEV.init();
        UHVSingleMachineRecipes.init();
        bioReactor.init();
        miscRecipes.init();
        QuantumComputerRecipes.init();
        CircuitAssemblyLineRecipes.init();
        chainUIV.init();
        AnnihilationRecipes.init();
    }
}
