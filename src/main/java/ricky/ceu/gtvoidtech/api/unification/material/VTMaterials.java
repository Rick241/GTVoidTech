package ricky.ceu.gtvoidtech.api.unification.material;

import gregtech.api.unification.material.Material;
import gregtech.common.items.MetaItems;

import ricky.ceu.gtvoidtech.api.ore.VTOrePrefix;
import ricky.ceu.gtvoidtech.api.unification.material.materials.VTMatBaseElementMaterials;
import ricky.ceu.gtvoidtech.api.unification.material.materials.VTNewUniqMaterials;
import ricky.ceu.gtvoidtech.api.unification.material.materials.VTSecondaryMaterials;
import ricky.ceu.gtvoidtech.api.unification.modifiedproperties.VTMaterialExtraFlags;
import ricky.ceu.gtvoidtech.api.unification.modifiedproperties.VTModifyProperties;

public class VTMaterials {

    public static Material HiPressureAir;
    public static Material LiquidCarbon;
    public static Material HiPressureArgon;
    public static Material DirtyArgon;
    public static Material SiliconCarbide;
    public static Material GalliumNitride;
    public static Material GrapheneOxide;
    public static Material Ethylanthraquinone;
    public static Material vda;
    public static Material bedrock_light_fraction;
    public static Material bedrock_heavy_fraction;
    public static Material HSLA_Steel;
    public static Material Aluminum_oxide;
    public static Material DIFTORBENZENFENON;
    public static Material HYDROHINON;
    public static Material POLYEFEIREFIRKETON;
    public static Material SiliconTetrachloride;
    public static Material Fluorobenzene;
    public static Material Difluorobenzophenone;
    public static Material Hydroquinone;
    public static Material PolyetherEtherKetone;
    public static Material AluminiumNitride;
    public static Material TantalumPentoxide;
    public static Material Permendur;
    public static Material BoronDopedSiliconCarbide;
    public static Material Vd;
    public static Material Unknown;
    public static Material void_capture_gel;
    public static Material void_saturated_gel;
    public static Material platinum_group_leach;
    public static Material palladium_enriched_solution;
    public static Material rhodium_iridium_leach;
    public static Material ruthenium_tetroxide_gas;
    public static Material osmium_tetroxide_gas;
    public static Material pgm_insoluble_residue;
    public static Material pgm_concentrate;
    public static Material palladium_sponge;
    public static Material ruthenium_sponge;
    public static Material ammonium_hexachloroplatinate;
    public static Material diamminedichloropalladium;
    public static Material ammonium_hexachloroiridate;
    public static Material ammonium_hexachlororhodate;
    public static Material ammonium_hexachlororuthenate;
    public static Material sodium_osmate;
    public static Material NickelSulfate;
    public static Material platinum_sponge;
    public static Material iridium_sponge;
    public static Material rhodium_sponge;
    public static Material osmium_sponge;
    public static Material Antimatter;
    public static Material ShewanellaBacteria;
    public static Material NutrientAgar;
    public static Material BiowareGrowthMedium; // Обогащённая нейро-питательная среда (Gregicality)
    public static Material EnzymaticSolution;   // Ферментный раствор для выделения и сборки ДНК
    public static Material NeuralStemCulture;
    public static Material Adamantium;

    // === UIV Optical Materials ===
    public static Material LithiumNiobate;
    public static Material IndiumGalliumArsenide;
    public static Material ZBLAN;
    public static Material ErbiumDopedZBLAN;
    public static Material PMMA;
    public static Material BariumBorate;
    public static Material OpticalCoolant;
    public static Material LiquidPhotopolymer;

    // ==============Жидкости==================
    public static Material Silane;
    public static Material Trimethylgallium;

    // ==============UEV Bio & Hybrid Materials==================
    public static Material Polyimide;
    public static Material ParyleneC;
    public static Material P3HT;
    public static Material TantalumNitride;
    public static Material SU8Photoresist;
    public static Material BariumTitanate;
    public static Material PEDOT_PSS;
    public static Material PPV;
    public static Material FullereneC60;
    public static Material ITO;
    public static Material MagnetitePolymer;
    public static Material SACSolder;
    public static Material PBSBuffer;
    public static Material PolysiloxaneHybrimer;
    public static Material CopperDiamond;
    public static Material PAOLubricant;

    public static Material Baryonic_Bedrock_Alloy;

    // === Annihilation Reactor Slag Materials ===
    public static Material SpentLeadBlanket;
    public static Material TritiatedLithiumSlag;

    public static void init() {
        MetaItems.addOrePrefix(VTOrePrefix.vt_nanites);

        VTMatBaseElementMaterials.register();
        VTSecondaryMaterials.register();
        VTNewUniqMaterials.register();
        VTMaterialExtraFlags.init();
    }

    public static void initChanges() {
        VTModifyProperties.init();

    }

    public static void initLateChangers() {
        VTModifyProperties.initLate();
    }
}
