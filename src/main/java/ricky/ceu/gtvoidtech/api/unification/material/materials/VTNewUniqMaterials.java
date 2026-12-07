package ricky.ceu.gtvoidtech.api.unification.material.materials;

import static ricky.ceu.gtvoidtech.api.unification.VTElements.*;
import static ricky.ceu.gtvoidtech.api.unification.material.materials.VTMatBaseElementMaterials.*;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.vtid;

import gregtech.api.items.metaitem.StandardMetaItem;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.info.MaterialIconSet;

import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;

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

        VTMaterials.vd = new Material.Builder(id++, vtid("vd"))
                .dust(7)
                .iconSet(MaterialIconSet.SHINY)
                .color(0x050505)
                .element(v)
                .build();
    }
}
