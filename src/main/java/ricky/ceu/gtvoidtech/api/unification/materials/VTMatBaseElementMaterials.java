package ricky.ceu.gtvoidtech.api.unification.materials;

import static gregtech.api.unification.material.Materials.*;
import static ricky.ceu.gtvoidtech.api.unification.VTElements.bd;
import static ricky.ceu.gtvoidtech.api.unification.VTElements.vd;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.vtid;

import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.info.MaterialIconSet;

import javax.swing.*;

public class VTMatBaseElementMaterials {

    public static int id = 4000;
    public static final MaterialIconSet vda_icons = new MaterialIconSet("vda");
    public static final MaterialIconSet bd_icons = new MaterialIconSet("bd");
    public static Material HiPressureAir;
    public static Material LiquidCarbon;
    public static Material HiPressureArgon;
    public static Material DirtyArgon;
    public static Material SiliconCarbide;
    public static Material GalliumNitride;
    public static Material GrapheneOxygen;


    public static void register() {
        VTMaterials.vda = new Material.Builder(id++, vtid("vda"))
                .dust(7)
                .iconSet(vda_icons)
                .color(0x504045)
                .element(vd)
                .build();

        VTMaterials.bedrock_dust = new Material.Builder(id++, vtid("bedrock_dust"))
                .dust(7)
                .iconSet(bd_icons)
                .color(0x705065)
                .element(bd)
                .build();

        HiPressureAir = new Material.Builder(id++, vtid("hight_pressure_air"))
                .color(0xFFFFFF)
                .gas()
                .build();

        LiquidCarbon = new Material.Builder(id++, vtid("fluid_carbon"))
                .color(0x101010)
                .liquid()
                .build();

        HiPressureArgon = new Material.Builder(id++, vtid("hipressure_argon"))
                .color(0x12FF12)
                .gas()
                .build();
        DirtyArgon = new Material.Builder(id++, vtid("dirty_argon"))
                .color(0x0C5BE)
                .gas()
                .build();
        SiliconCarbide = new Material.Builder(id++, vtid("silicone_carbide"))
                .color(0x808080)
                .dust()
                .components(Silicon, 1, Carbon, 1)
                .build();
        GalliumNitride = new Material.Builder(id++, vtid("gallium_nitride"))
                .color(0xFFAE00)
                .dust()
                .components(Gallium, 2, Nitrogen, 1)
                .build();

        GrapheneOxygen = new Material.Builder(id++, vtid("graphene_oxygen"))
                .color(0x404040)
                .dust().iconSet(MaterialIconSet.SHINY)
                .components(Graphene, 1, Oxygen, 1)
                .build();
    }
}
