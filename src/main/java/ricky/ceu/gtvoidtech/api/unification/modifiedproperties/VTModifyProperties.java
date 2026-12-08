package ricky.ceu.gtvoidtech.api.unification.modifiedproperties;

import static gregtech.api.unification.material.properties.PropertyKey.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;

import gregtech.api.GTValues;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.material.properties.*;

public final class VTModifyProperties {

    public static void init() {
        ingots();
        dusts();

        if (!Materials.Graphite.hasProperty(PropertyKey.WIRE)) {
            Materials.Graphite.setProperty(PropertyKey.WIRE,
                    new WireProperties(
                            (int) GTValues.V[GTValues.EV], 2, 4));
        }
    }

    public static void initLate() {}

    private static void ingots() {
        Material[] materials = { vda };
        for (Material material : materials) {
            if (material.hasProperty(INGOT)) continue;
            material.setProperty(INGOT, new IngotProperty());
        }
    }

    private static void dusts() {
        Material[] materials = { vda };
        for (Material material : materials) {
            if (material.hasProperty(DUST)) continue;
            material.setProperty(DUST, new DustProperty());
        }
    }
}
