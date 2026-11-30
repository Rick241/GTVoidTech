package ricky.ceu.gtvoidtech.api.unification.material.materials;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.material.info.MaterialFlags.GENERATE_DENSE;
import static gregtech.api.unification.material.info.MaterialFlags.GENERATE_FINE_WIRE;
import static gregtech.api.unification.material.info.MaterialFlags.GENERATE_FRAME;
import static gregtech.api.unification.material.info.MaterialFlags.GENERATE_GEAR;
import static gregtech.api.unification.material.info.MaterialFlags.GENERATE_RING;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.vtid;

import gregtech.api.items.metaitem.StandardMetaItem;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.info.MaterialIconSet;
import gregtech.api.unification.material.properties.BlastProperty;
import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;

public class VTMatBaseElementMaterials extends StandardMetaItem {


    public VTMatBaseElementMaterials() {
        super();
        setCreativeTab(GTApi.TAB_VT);
    }

    public static int id = VTConfigHolder.startIDs.customMaterialId;

    public static final MaterialIconSet vda_icons = new MaterialIconSet("vda");
    public static final MaterialIconSet bd_icons = new MaterialIconSet("bd");


    public static void register() {


        VTMaterials.HiPressureAir = new Material.Builder(id++, vtid("hight_pressure_air"))
                .color(0xFFFFFF)
                .gas()
                .build();

        VTMaterials.LiquidCarbon = new Material.Builder(id++, vtid("fluid_carbon"))
                .color(0x101010)
                .liquid()
                .build();

        VTMaterials.HiPressureArgon = new Material.Builder(id++, vtid("hipressure_argon"))
                .color(0x12FF12)
                .gas()
                .build();

        VTMaterials.DirtyArgon = new Material.Builder(id++, vtid("dirty_argon"))
                .color(0x0C5BE)
                .gas()
                .build();

        VTMaterials.SiliconCarbide = new Material.Builder(id++, vtid("silicone_carbide"))
                .color(0x808080)
                .dust()
                .components(Silicon, 1, Carbon, 1)
                .build();

        VTMaterials.GalliumNitride = new Material.Builder(id++, vtid("gallium_nitride"))
                .color(0xFFAE00)
                .dust()
                .components(Gallium, 2, Nitrogen, 1)
                .build();

        VTMaterials.GrapheneOxygen = new Material.Builder(id++, vtid("graphene_oxygen"))
                .color(0x404040)
                .dust().iconSet(MaterialIconSet.SHINY)
                .components(Graphene, 1, Oxygen, 1)
                .build();

        VTMaterials.Ethylanthraquinone = new Material.Builder(id++, vtid("ethylanthraquinone"))
                .color(0x405060)
                .dust().iconSet(MaterialIconSet.SHINY)
                .components(Carbon, 16, Hydrogen, 12, Oxygen, 2)
                .build();

        VTMaterials.HSLA_Steel = new Material.Builder(id++, vtid("hsla_steel_100"))
                .dust()
                .ingot()
                .fluid()
                .color(0x113311).iconSet(MaterialIconSet.METALLIC)
                .flags(EXT2_METAL, GENERATE_FRAME, GENERATE_RING, GENERATE_GEAR, GENERATE_DENSE, GENERATE_FINE_WIRE)
                .components(Carbon, 1, Copper, 1, Molybdenum, 1, Niobium, 1, Titanium, 1, Vanadium, 1)
                .rotorStats(10.0f, 8.0f, 5120)
                .blast(b -> b
                        .temp(5000, BlastProperty.GasTier.HIGH)
                        .blastStats(VA[EV], 1400)
                        .vacuumStats(VA[HV]))
                .build();

        VTMaterials.Aluminum_oxide = new Material.Builder(id++, vtid("aluminum_oxide"))
                .ingot()
                .color(0xE8E0D8)
                .flags(EXT2_METAL, GENERATE_FRAME, GENERATE_RING, GENERATE_GEAR, GENERATE_DENSE)
                .components(Aluminium, 3, Oxygen, 2)
                .build();

        VTMaterials.DIFTORBENZENFENON = new Material.Builder(id++, vtid("diftorbenzenfenon"))
                .fluid().iconSet(MaterialIconSet.FLUID)
                .color(0x969696)
                .build();

        VTMaterials.HYDROHINON = new Material.Builder(id++, vtid("hydro_hinon"))
                .fluid().iconSet(MaterialIconSet.FLUID)
                .color(0x969696)
                .build();

        VTMaterials.POLYEFEIREFIRKETON = new Material.Builder(id++, vtid("polyefirefirketon"))
                .fluid().iconSet(MaterialIconSet.FLUID)
                .color(0xEAAD8A)
                .flags(EXT2_METAL)
                .build();
    }
}
