package ricky.ceu.gtvoidtech.api.ore;

import static gregtech.api.unification.ore.OrePrefix.Flags.ENABLE_UNIFICATION;

import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.info.MaterialIconType;
import gregtech.api.unification.ore.OrePrefix;

import ricky.ceu.gtvoidtech.api.unification.material.materialinfo.VTMatIconType;
import ricky.ceu.gtvoidtech.api.unification.material.materialinfo.VTMaterialFlags;

public class VTOrePrefix extends OrePrefix {

    public static final VTOrePrefix vt_nanites = new VTOrePrefix("vt_nanites", -1, null, VTMatIconType.vt_nanites,
            ENABLE_UNIFICATION, mat -> mat.hasFlag(VTMaterialFlags.GENERATE_VT_NANITES));

    public VTOrePrefix(String name, long materialAmount, @Nullable Material material,
                       @Nullable MaterialIconType materialIconType, long flags,
                       @Nullable Predicate<Material> condition) {
        super(name, materialAmount, material, materialIconType, flags, condition);
    }
}
