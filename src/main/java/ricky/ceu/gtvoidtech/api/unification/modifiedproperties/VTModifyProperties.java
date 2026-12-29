package ricky.ceu.gtvoidtech.api.unification.modifiedproperties;

import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.material.properties.PropertyKey.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import gregtech.api.GTValues;
import gregtech.api.fluids.FluidBuilder;
import gregtech.api.fluids.store.FluidStorageKeys;
import gregtech.api.recipes.ModHandler;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.material.info.MaterialFlags;
import gregtech.api.unification.material.properties.*;
import gregtech.api.unification.ore.OrePrefix;
import net.minecraft.item.ItemStack;

public final class VTModifyProperties {

    public static void init() {
        ingots();
        dusts();
        fluids();

        if (!Graphite.hasProperty(PropertyKey.WIRE)) {
            Graphite.setProperty(PropertyKey.WIRE,
                    new WireProperties(
                            (int) GTValues.V[GTValues.EV], 2, 4));
        }
    }

    public static void initLate() {

        OrePrefix[] prefixes = {
                OrePrefix.ore,
                OrePrefix.oreNetherrack,
                OrePrefix.oreEndstone,
                OrePrefix.oreBasalt,
                OrePrefix.oreBlackgranite,
                OrePrefix.oreMarble,
                OrePrefix.oreRedgranite,
                OrePrefix.oreSand,
                OrePrefix.crushed,
                OrePrefix.crushedPurified,
                OrePrefix.crushedCentrifuged,
                OrePrefix.dust,
                OrePrefix.dustImpure,
                OrePrefix.dustPure
        };
        for (OrePrefix prefix : prefixes) {
            ItemStack stack = OreDictUnifier.get(prefix, Materials.Platinum);
            if (!stack.isEmpty()) {
                ModHandler.removeFurnaceSmelting(stack);
            }
        }
    }

    private static void ingots() {
        Material[] materials = {
                vda,
                Graphite,
                Dubnium,
                Seaborgium,
                Curium,
                Erbium
        };
        for (Material material : materials) {
            if (material != null && !material.hasProperty(INGOT)) {
                material.setProperty(INGOT, new IngotProperty());
            }
        }
    }

    private static void dusts() {
        Material[] materials = {
                vda,
                Dubnium,
                Seaborgium,
                Curium,
                Erbium
        };
        for (Material material : materials) {
            if (material != null && !material.hasProperty(DUST)) {
                material.setProperty(DUST, new DustProperty());
            }
        }
    }

    private static void fluids() {
        Material[] materials = {
                Dubnium,
                Curium,
                Seaborgium,
                Erbium
        };
        for (Material material : materials) {
            if (material != null && !material.hasProperty(FLUID)) {
                material.setProperty(FLUID, new FluidProperty(FluidStorageKeys.LIQUID, new FluidBuilder()));
            }
        }
    }

}
