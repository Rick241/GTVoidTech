package ricky.ceu.gtvoidtech.api.unification.modifiedproperties;

import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.material.info.MaterialFlags.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.material.info.MaterialFlag;

import gregicality.multiblocks.api.unification.GCYMMaterials;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.api.unification.material.materials.VTMatBaseElementMaterials;

public final class VTMaterialExtraFlags {

    public static void setFlags(Material[] materials, MaterialFlag... flags) {
        for (Material material : materials) {
            material.addFlags(flags);
        }
    }

    public static void init() {
        doublePlates();
        densePlates();
        screwsBolts();
        frameBoxes();
        smallGears();
        fineWire();
        longRods();
        rotors();
        plates();
        gears();
        rings();
        rods();
        foils();
        rounds();
        longrod();
    }

    private static void longrod() {
        Material[] materials = {
        };
        setFlags(materials, GENERATE_LONG_ROD);
    }

    private static void doublePlates() {
        Material[] materials = { vda };

        setFlags(materials, GENERATE_DOUBLE_PLATE);
    }

    private static void foils() {
        Material[] materials = {
                Graphene,
                GrapheneOxide,
                Polybenzimidazole,
                SiliconeRubber,
                Chrome,
                Nickel,
                Americium,
                Naquadria
        };

        setFlags(materials, GENERATE_FOIL);
    }

    private static void densePlates() {
        Material[] materials = { vda };

        setFlags(materials, GENERATE_DENSE);
    }

    private static void screwsBolts() {
        Material[] materials = { GCYMMaterials.MaragingSteel300, GCYMMaterials.HastelloyX };
        setFlags(materials, GENERATE_BOLT_SCREW);
    }

    private static void frameBoxes() {
        Material[] materials = { vda, Materials.Electrum, Materials.Osmiridium, Materials.Trinium,
                Materials.Tritanium, GCYMMaterials.TitaniumCarbide };

        setFlags(materials, GENERATE_FRAME);
    }

    private static void smallGears() {
        Material[] materials = { vda, Materials.Neutronium };

        setFlags(materials, GENERATE_SMALL_GEAR);
    }

    private static void fineWire() {
        Material[] materials = { vda, RutheniumTriniumAmericiumNeutronate };

        setFlags(materials, GENERATE_FINE_WIRE);
    }

    private static void longRods() {
        Material[] materials = { vda };

        setFlags(materials, GENERATE_LONG_ROD);
    }

    private static void rotors() {
        Material[] materials = { vda, Neutronium };

        setFlags(materials, GENERATE_ROTOR);
    }

    private static void plates() {
        Material[] materials = { vda };

        setFlags(materials, GENERATE_PLATE);
    }

    private static void gears() {
        Material[] materials = { vda };

        setFlags(materials, GENERATE_GEAR);
    }

    private static void rings() {
        Material[] materials = { vda, Tungsten, Neutronium };

        setFlags(materials, GENERATE_RING);
    }

    private static void rods() {
        Material[] materials = { vda };

        setFlags(materials, GENERATE_ROD);
    }

    private static void rounds() {
        Material[] materials = { Materials.Neutronium };

        setFlags(materials, GENERATE_ROUND);
    }
}
