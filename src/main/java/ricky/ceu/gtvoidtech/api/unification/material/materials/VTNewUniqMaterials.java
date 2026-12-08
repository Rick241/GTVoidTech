package ricky.ceu.gtvoidtech.api.unification.material.materials;

import static ricky.ceu.gtvoidtech.api.unification.VTElements.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.void_capture_gel;
import static ricky.ceu.gtvoidtech.api.unification.material.materials.VTMatBaseElementMaterials.*;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.vtid;

import gregtech.api.fluids.FluidBuilder;
import gregtech.api.items.metaitem.StandardMetaItem;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.material.info.MaterialFlags;
import gregtech.api.unification.material.info.MaterialIconSet;

import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;

public class VTNewUniqMaterials extends StandardMetaItem {

    public static int id = VTMaterials.id;

    public VTNewUniqMaterials() {
        super();
        setCreativeTab(GTApi.TAB_VT);
    }

    public static void register() {
        VTMaterials.vda = new Material.Builder(id++, vtid("vda"))
                .dust(7)
                .iconSet(vda_icons)
                .color(0x504045)
                .element(vda)
                .build();

        VTMaterials.bedrock_dust = new Material.Builder(id++, vtid("bedrock_dust"))
                .dust(7)
                .iconSet(bd_icons)
                .color(0x705065)
                .element(bd)
                .build();

        VTMaterials.Vd = new Material.Builder(id++, vtid("vd"))
                .dust(7)
                .iconSet(MaterialIconSet.SHINY)
                .color(0x050505)
                .element(Vd)
                .build();

        VTMaterials.Unknown = new Material.Builder(id++, vtid("Unknown"))
                .dust(7)
                .iconSet(MaterialIconSet.SHINY)
                .color(0x050505)
                .element(v)
                .build();

        VTMaterials.void_capture_gel = new Material.Builder(id++, vtid("void_capture_gel"))
                .liquid(new FluidBuilder().temperature(295))
                .color(0x2EC4B6)
                .components(Materials.SiliconeRubber, 1, Materials.Glycerol, 1)
                .build();

        VTMaterials.void_saturated_gel = new Material.Builder(id++, vtid("void_saturated_gel"))
                .liquid(new FluidBuilder().temperature(310))
                .color(0x5A189A)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .components(void_capture_gel, 1, VTMaterials.Unknown, 1)
                .build();
    }
}
