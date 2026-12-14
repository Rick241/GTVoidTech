package ricky.ceu.gtvoidtech.recipes.singleMachinesRecipes;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static gregtech.common.items.MetaItems.*;
import static gregtech.common.metatileentities.MetaTileEntities.*;

import gregtech.api.recipes.ModHandler;
import gregtech.api.unification.material.MarkerMaterials;
import gregtech.api.unification.stack.UnificationEntry;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;

public class UHVSingleMachineRecipes {
    public static void init() {
        Object hullUHV = HULL[UHV].getStackForm();
        Object wireUHV = new UnificationEntry(wireGtSingle, Europium);
        Object circuitUHV = new UnificationEntry(circuit, MarkerMaterials.Tier.UHV);
        Object glass = new ItemStack(Blocks.GLASS);
        Object grinder = VTMetaItems.CARBID_TUNGSTEN_GRINDER.getStackForm();

        // 1. ZPM Macerator
        ModHandler.removeRecipeByOutput(MACERATOR[ZPM].getStackForm());
        ModHandler.addShapedRecipe(true, "macerator.zpm", MACERATOR[ZPM].getStackForm(),
                "QWE",
                "KKD",
                "ZZK",
                'Q', ELECTRIC_PISTON_ZPM,
                'W', ELECTRIC_MOTOR_ZPM,
                'E', grinder,
                'K', new UnificationEntry(cableGtSingle, VanadiumGallium),
                'D', HULL[ZPM].getStackForm(),
                'Z', new UnificationEntry(circuit, MarkerMaterials.Tier.ZPM)
        );

        // 2. UV Macerator
        ModHandler.removeRecipeByOutput(MACERATOR[UV].getStackForm());
        ModHandler.addShapedRecipe(true, "macerator.uv", MACERATOR[UV].getStackForm(),
                "QWE",
                "KKD",
                "ZZK",
                'Q', ELECTRIC_PISTON_UV,
                'W', ELECTRIC_MOTOR_UV,
                'E', grinder,
                'K', new UnificationEntry(cableGtSingle, YttriumBariumCuprate),
                'D', HULL[UV].getStackForm(),
                'Z', new UnificationEntry(circuit, MarkerMaterials.Tier.UV)
        );

        //Crafting carbide tungsten grinder
        ModHandler.addShapedRecipe(true, "carbid_tungsten_grinder",
                VTMetaItems.CARBID_TUNGSTEN_GRINDER.getStackForm(),
                "WPW",
                "PGP",
                "WPW",
                'W', new UnificationEntry(dust, TungstenCarbide),
                'P', new UnificationEntry(plate, Duranium),
                'G', COMPONENT_GRINDER_DIAMOND
        );


        // Удаляем стандартный рецепт дробителя GTCEu
        ModHandler.removeRecipeByOutput(MACERATOR[UHV].getStackForm());

        ModHandler.addShapedRecipe(true, "electric_macerator.uhv", MACERATOR[UHV].getStackForm(),
                "QWE",
                "KKD",
                "ZZK",
                'Q', ELECTRIC_PISTON_UHV,
                'W', ELECTRIC_MOTOR_UHV,
                'E', grinder,
                'K', wireUHV,
                'D', hullUHV,
                'Z', circuitUHV
        );

        // 1. Epic Electric Furnace
        ModHandler.addShapedRecipe(true, "electric_furnace.uhv", ELECTRIC_FURNACE[UHV].getStackForm(),
                "CWC",
                "WHW",
                "XWX",
                'C', circuitUHV,
                'W', new UnificationEntry(wireGtQuadruple, RutheniumTriniumAmericiumNeutronate),
                'H', hullUHV,
                'X', wireUHV);

        // 2. Epic Alloy Smelter
        ModHandler.addShapedRecipe(true, "alloy_smelter.uhv", ALLOY_SMELTER[UHV].getStackForm(),
                "CWC",
                "WHW",
                "XWX",
                'C', circuitUHV,
                'W', new UnificationEntry(wireGtOctal, RutheniumTriniumAmericiumNeutronate),
                'H', hullUHV,
                'X', wireUHV);

        // 3. Epic Chemical Reactor
        ModHandler.addShapedRecipe(true, "chemical_reactor.uhv", CHEMICAL_REACTOR[UHV].getStackForm(),
                "GRG",
                "XMX",
                "CHC",
                'G', glass,
                'R', new UnificationEntry(rotor, Neutronium),
                'X', wireUHV,
                'M', ELECTRIC_MOTOR_UHV,
                'C', circuitUHV,
                'H', hullUHV);

        // 4. Epic Electrolyzer
        ModHandler.addShapedRecipe(true, "electrolyzer.uhv", ELECTROLYZER[UHV].getStackForm(),
                "WGW",
                "WHW",
                "CXC",
                'W', new UnificationEntry(wireGtSingle, Europium),
                'G', glass,
                'H', hullUHV,
                'C', circuitUHV,
                'X', wireUHV);

        // 5. Epic Electromagnetic Separator
        ModHandler.addShapedRecipe(true, "electromagnetic_separator.uhv", ELECTROMAGNETIC_SEPARATOR[UHV].getStackForm(),
                "VSX",
                "SHW",
                "CSW",
                'V', CONVEYOR_MODULE_UHV,
                'S', new UnificationEntry(stick, Neutronium),
                'X', wireUHV,
                'H', hullUHV,
                'W', new UnificationEntry(wireGtQuadruple, RutheniumTriniumAmericiumNeutronate),
                'C', circuitUHV);

        // 6. Epic Extruder
        ModHandler.addShapedRecipe(true, "extruder.uhv", EXTRUDER[UHV].getStackForm(),
                "WWC",
                "PHF",
                "WWC",
                'W', new UnificationEntry(wireGtQuadruple, RutheniumTriniumAmericiumNeutronate),
                'C', circuitUHV,
                'P', ELECTRIC_PISTON_UHV,
                'H', hullUHV,
                'F', new UnificationEntry(pipeNormalFluid, Neutronium));

        // 7. Epic Fluid Heater
        ModHandler.addShapedRecipe(true, "fluid_heater.uhv", FLUID_HEATER[UHV].getStackForm(),
                "WGW",
                "FHF",
                "CXC",
                'W', new UnificationEntry(wireGtQuadruple, RutheniumTriniumAmericiumNeutronate),
                'G', glass,
                'F', new UnificationEntry(pipeNormalFluid, Neutronium),
                'H', hullUHV,
                'C', circuitUHV,
                'X', wireUHV);

        // 8. Epic Mixer
        ModHandler.addShapedRecipe(true, "mixer.uhv", MIXER[UHV].getStackForm(),
                "GRG",
                "GMG",
                "CHC",
                'G', glass,
                'R', new UnificationEntry(rotor, Neutronium),
                'M', ELECTRIC_MOTOR_UHV,
                'C', circuitUHV,
                'H', hullUHV);

        // 9. Epic Ore Washing Plant
        ModHandler.addShapedRecipe(true, "ore_washer.uhv", ORE_WASHER[UHV].getStackForm(),
                "RGR",
                "CMC",
                "XHX",
                'R', new UnificationEntry(rotor, Neutronium),
                'G', glass,
                'C', circuitUHV,
                'M', ELECTRIC_MOTOR_UHV,
                'X', wireUHV,
                'H', hullUHV);

        // 10. Epic Polarizer
        ModHandler.addShapedRecipe(true, "polarizer.uhv", POLARIZER[UHV].getStackForm(),
                "WSW",
                "XHX",
                "WSW",
                'W', new UnificationEntry(wireGtQuadruple, RutheniumTriniumAmericiumNeutronate),
                'S', new UnificationEntry(stick, Neutronium),
                'X', wireUHV,
                'H', hullUHV);

        // 11. Epic Thermal Centrifuge
        ModHandler.addShapedRecipe(true, "thermal_centrifuge.uhv", THERMAL_CENTRIFUGE[UHV].getStackForm(),
                "CMC",
                "WHW",
                "XMX",
                'C', circuitUHV,
                'M', ELECTRIC_MOTOR_UHV,
                'W', new UnificationEntry(wireGtQuadruple, RutheniumTriniumAmericiumNeutronate),
                'H', hullUHV,
                'X', wireUHV);
    }
}
