package ricky.ceu.gtvoidtech.api.unification.modifiedproperties;

import static gregicality.multiblocks.api.unification.GCYMMaterials.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.material.info.MaterialFlags.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.material.info.MaterialFlag;

public final class VTMaterialExtraFlags {

    public static void setFlags(Material[] materials, MaterialFlag... flags) {
        for (Material material : materials) {
            if (material != null) {
                material.addFlags(flags);
            }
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
    }

    private static void doublePlates() {
        Material[] materials = {
                vda
        };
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
                Naquadria,
                GalliumNitride,
                SiliconCarbide,
                Seaborgium
        };
        setFlags(materials, GENERATE_FOIL);
    }

    private static void densePlates() {
        Material[] materials = {
                vda
        };
        setFlags(materials, GENERATE_DENSE);
    }

    private static void screwsBolts() {
        Material[] materials = {
                MaragingSteel300,
                HastelloyX,
                Baryonic_Bedrock_Alloy,
                Dubnium,
                Seaborgium
        };
        setFlags(materials, GENERATE_BOLT_SCREW);
    }

    private static void frameBoxes() {
        Material[] materials = {
                vda,
                Electrum,
                Osmiridium,
                Trinium,
                Tritanium,
                TitaniumCarbide,
                Baryonic_Bedrock_Alloy,
                Dubnium,
                Seaborgium
        };
        setFlags(materials, GENERATE_FRAME);
    }

    private static void smallGears() {
        Material[] materials = {
                vda,
                Neutronium
        };
        setFlags(materials, GENERATE_SMALL_GEAR);
    }

    private static void fineWire() {
        // Убрали Baryonic_Bedrock_Alloy, если у него нет .cableProperties(...)
        // Добавили Silver для рецепта мемристорной матрицы
        Material[] materials = {
                vda,
                RutheniumTriniumAmericiumNeutronate,
                Silver
        };
        setFlags(materials, GENERATE_FINE_WIRE);
    }

    private static void longRods() {
        Material[] materials = {
                vda
        };
        setFlags(materials, GENERATE_LONG_ROD);
    }

    private static void rotors() {
        Material[] materials = {
                vda,
                Neutronium,
                Seaborgium
        };
        setFlags(materials, GENERATE_ROTOR);
    }

    private static void plates() {
        Material[] materials = {
                vda,
                Baryonic_Bedrock_Alloy,
                Seaborgium
        };
        setFlags(materials, GENERATE_PLATE);
    }

    private static void gears() {
        Material[] materials = {
                vda
        };
        setFlags(materials, GENERATE_GEAR);
    }

    private static void rings() {
        Material[] materials = {
                vda,
                Tungsten,
                Neutronium };
        setFlags(materials, GENERATE_RING);
    }

    private static void rods() {
        Material[] materials = {
                vda,
                Baryonic_Bedrock_Alloy
        };
        setFlags(materials, GENERATE_ROD);
    }

    private static void rounds() {
        Material[] materials = {
                Neutronium
        };
        setFlags(materials, GENERATE_ROUND);
    }
}
