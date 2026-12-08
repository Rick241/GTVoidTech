package ricky.ceu.gtvoidtech.api.unification.material.materials;

import static gregtech.api.GTValues.*;
import static gregtech.api.recipes.RecipeMaps.BLAST_RECIPES;
import static gregtech.api.recipes.RecipeMaps.DISTILLATION_RECIPES;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.material.info.MaterialFlags.*;
import static gregtech.api.unification.ore.OrePrefix.*;
import static ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps.HOT_ISOSTATIC_FURNACE;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.*;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.vtid;

import gregtech.api.fluids.FluidBuilder;
import gregtech.api.items.metaitem.StandardMetaItem;
import gregtech.api.recipes.GTRecipeHandler;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.material.info.MaterialFlags;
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

    public static int id = VTConfigHolder.startIDs.uniqMaterialId;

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
                .color(0x12ff10)
                .gas()
                .build();

        SiliconCarbide = new Material.Builder(id++, vtid("silicon_carbide"))
                .dust()
                .gem()
                .color(0x2B303A)
                .flags(GENERATE_PLATE, GENERATE_ROD, DISABLE_DECOMPOSITION)
                .components(Silicon, 1, Carbon, 1)
                .build();

        VTMaterials.GalliumNitride = new Material.Builder(id++, vtid("gallium_nitride"))
                .dust()
                .gem()
                .color(0xE6D8A8)
                .iconSet(MaterialIconSet.SHINY)
                .flags(GENERATE_PLATE, GENERATE_LENS, DISABLE_DECOMPOSITION)
                .components(Gallium, 1, Nitrogen, 1)
                .build();

        VTMaterials.GrapheneOxide = new Material.Builder(id++, vtid("graphene_oxide"))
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
                .components(Carbon, 3, Copper, 2, Molybdenum, 1, NiobiumTitanium, 1, Chrome, 1, Vanadium, 1)
                .rotorStats(10.0f, 8.0f, 5120)
                .blast(b -> b
                        .temp(5000, BlastProperty.GasTier.HIGH)
                        .blastStats(VA[EV], 1400)
                        .vacuumStats(VA[HV]))
                .build();

        VTMaterials.Aluminum_oxide = new Material.Builder(id++, vtid("aluminum_oxide"))
                .ingot()
                .color(0xE8E0D8)
                .flags(EXT2_METAL, GENERATE_FRAME, GENERATE_RING, GENERATE_GEAR, GENERATE_DENSE,
                        DECOMPOSITION_BY_ELECTROLYZING)
                .components(Aluminium, 2, Oxygen, 3)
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

        VTMaterials.SiliconTetrachloride = new Material.Builder(id++, vtid("silicon_tetrachloride"))
                .fluid()
                .color(0xD8E2DC)
                .flags(DISABLE_DECOMPOSITION)
                .components(Silicon, 1, Chlorine, 4)
                .build();

        // ===============Жидкости==============
        VTMaterials.Silane = new Material.Builder(id++, vtid("silane"))
                .gas()
                .color(0xC8D8E8)
                .components(Silicon, 1, Hydrogen, 4)
                .build();

        VTMaterials.Trimethylgallium = new Material.Builder(id++, vtid("trimethylgallium"))
                .fluid()
                .color(0xD0E0E8)
                .flags(DISABLE_DECOMPOSITION)
                .components(Gallium, 1, Carbon, 3, Hydrogen, 9)
                .build();

        VTMaterials.Fluorobenzene = new Material.Builder(id++, vtid("fluorobenzene"))
                .fluid()
                .color(0xD6E4A8)
                .flags(DISABLE_DECOMPOSITION)
                .components(Carbon, 6, Hydrogen, 5, Fluorine, 1)
                .build();

        VTMaterials.Difluorobenzophenone = new Material.Builder(id++, vtid("difluorobenzophenone"))
                .fluid()
                .color(0xC8D890)
                .flags(DISABLE_DECOMPOSITION)
                .components(Carbon, 13, Hydrogen, 8, Fluorine, 2, Oxygen, 1)
                .build();

        VTMaterials.Hydroquinone = new Material.Builder(id++, vtid("hydroquinone"))
                .fluid()
                .color(0xB89888)
                .flags(DISABLE_DECOMPOSITION)
                .components(Carbon, 6, Hydrogen, 6, Oxygen, 2)
                .build();

        VTMaterials.PolyetherEtherKetone = new Material.Builder(id++, vtid("polyether_ether_ketone"))
                .ingot() // Позволяет отливать слитки/пластины PEEK при необходимости
                .fluid() // Расплавленный PEEK для Ассемблера!
                .color(0x8C7B6B) // Характерный серо-бежевый цвет инженерного пластика PEEK
                .iconSet(MaterialIconSet.DULL)
                .flags(GENERATE_PLATE, GENERATE_FOIL, DISABLE_DECOMPOSITION)
                .components(Carbon, 19, Hydrogen, 12, Oxygen, 3)
                .build();

        // 1. Нитрид алюминия (AlN) — керамическая подложка и резистивный слой
        VTMaterials.AluminiumNitride = new Material.Builder(id++, vtid("aluminium_nitride"))
                .dust()
                .color(0xD8E2E8)
                .iconSet(MaterialIconSet.DULL)
                .flags(GENERATE_PLATE, DISABLE_DECOMPOSITION)
                .components(Aluminium, 1, Nitrogen, 1)
                .build();

        // 2. Пентоксид тантала (Ta2O5) — диэлектрик с высокой проницаемостью для конденсаторов
        VTMaterials.TantalumPentoxide = new Material.Builder(id++, vtid("tantalum_pentoxide"))
                .dust()
                .color(0xE8EEF5)
                .iconSet(MaterialIconSet.FINE)
                .flags(DISABLE_DECOMPOSITION)
                .components(Tantalum, 2, Oxygen, 5)
                .build();

        // 3. Пермендюр (Fe10Co10V) — магнитомягкий сплав для сердечников индукторов
        VTMaterials.Permendur = new Material.Builder(id++, vtid("permendur"))
                .dust()
                .ingot()
                .fluid()
                .color(0x526478)
                .iconSet(MaterialIconSet.METALLIC)
                .flags(GENERATE_PLATE, GENERATE_ROD, GENERATE_RING, DISABLE_DECOMPOSITION)
                .components(Iron, 10, Cobalt, 10, Vanadium, 1)
                .blast(b -> b
                        .temp(2200, BlastProperty.GasTier.MID)
                        .blastStats(VA[HV], 600))
                .build();

        // 4. Легированный бором карбид кремния (SiC·B) — полупроводник для диодов
        VTMaterials.BoronDopedSiliconCarbide = new Material.Builder(id++, vtid("boron_doped_silicon_carbide"))
                .dust()
                .color(0x36424E)
                .iconSet(MaterialIconSet.SHINY)
                .flags(DISABLE_DECOMPOSITION, GENERATE_PLATE)
                .components(SiliconCarbide, 1, Boron, 1)
                .build();

        VTMaterials.platinum_group_leach = new Material.Builder(id++, vtid("platinum_group_leach"))
                .liquid(new FluidBuilder().temperature(350))
                .color(0xD4A017)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.palladium_enriched_solution = new Material.Builder(id++, vtid("palladium_enriched_solution"))
                .liquid(new FluidBuilder().temperature(320))
                .color(0xB85D19)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.rhodium_iridium_leach = new Material.Builder(id++, vtid("rhodium_iridium_leach"))
                .liquid(new FluidBuilder().temperature(340))
                .color(0x8B2635)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.ruthenium_tetroxide_gas = new Material.Builder(id++, vtid("ruthenium_tetroxide_gas"))
                .gas(new FluidBuilder().temperature(380))
                .color(0xC29B0C)
                .components(Materials.Ruthenium, 1, Materials.Oxygen, 4)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.osmium_tetroxide_gas = new Material.Builder(id++, vtid("osmium_tetroxide_gas"))
                .gas(new FluidBuilder().temperature(403))
                .color(0x9BB0C1)
                .components(Materials.Osmium, 1, Materials.Oxygen, 4)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.pgm_insoluble_residue = new Material.Builder(id++, vtid("pgm_insoluble_residue"))
                .dust()
                .color(0x3B3838)
                .iconSet(MaterialIconSet.DULL)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.ammonium_hexachloroplatinate = new Material.Builder(id++, vtid("ammonium_hexachloroplatinate"))
                .dust()
                .color(0xF4D03F)
                .iconSet(MaterialIconSet.FINE)
                .components(Materials.Nitrogen, 2, Materials.Hydrogen, 8, Materials.Platinum, 1, Materials.Chlorine, 6)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.diamminedichloropalladium = new Material.Builder(id++, vtid("diamminedichloropalladium"))
                .dust()
                .color(0xE67E22)
                .iconSet(MaterialIconSet.FINE)
                .components(Materials.Palladium, 1, Materials.Nitrogen, 2, Materials.Hydrogen, 6, Materials.Chlorine, 2)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.ammonium_hexachloroiridate = new Material.Builder(id++, vtid("ammonium_hexachloroiridate"))
                .dust()
                .color(0x7B241C)
                .iconSet(MaterialIconSet.FINE)
                .components(Materials.Nitrogen, 2, Materials.Hydrogen, 8, Materials.Iridium, 1, Materials.Chlorine, 6)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.ammonium_hexachlororhodate = new Material.Builder(id++, vtid("ammonium_hexachlororhodate"))
                .dust()
                .color(0xC0392B)
                .iconSet(MaterialIconSet.FINE)
                .components(Materials.Nitrogen, 3, Materials.Hydrogen, 12, Materials.Rhodium, 1, Materials.Chlorine, 6)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.ammonium_hexachlororuthenate = new Material.Builder(id++, vtid("ammonium_hexachlororuthenate"))
                .dust()
                .color(0x5B2C6F)
                .iconSet(MaterialIconSet.FINE)
                .components(Materials.Nitrogen, 2, Materials.Hydrogen, 8, Materials.Ruthenium, 1, Materials.Chlorine, 6)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.sodium_osmate = new Material.Builder(id++, vtid("sodium_osmate"))
                .dust()
                .color(0x2E4053)
                .iconSet(MaterialIconSet.FINE)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.NickelSulfate = new Material.Builder(id++, vtid("nickel_sulfate"))
                .dust()
                .fluid()
                .color(0x27AE60)
                .iconSet(MaterialIconSet.SHINY)
                .components(Nickel, 1, Sulfur, 1, Oxygen, 4)
                .flags(DECOMPOSITION_BY_ELECTROLYZING)
                .build();

        VTMaterials.platinum_sponge = new Material.Builder(id++, vtid("platinum_sponge"))
                .dust()
                .color(0xE5E7E9)
                .iconSet(MaterialIconSet.SAND)
                .components(Materials.Platinum, 1)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.iridium_sponge = new Material.Builder(id++, vtid("iridium_sponge"))
                .dust()
                .color(0xD5DBDB)
                .iconSet(MaterialIconSet.SAND)
                .components(Materials.Iridium, 1)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.rhodium_sponge = new Material.Builder(id++, vtid("rhodium_sponge"))
                .dust()
                .color(0xEAEDED)
                .iconSet(MaterialIconSet.SAND)
                .components(Materials.Rhodium, 1)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

        VTMaterials.osmium_sponge = new Material.Builder(id++, vtid("osmium_sponge"))
                .dust()
                .color(0x85929E)
                .iconSet(MaterialIconSet.SAND)
                .components(Materials.Osmium, 1)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION)
                .build();

    }
}
