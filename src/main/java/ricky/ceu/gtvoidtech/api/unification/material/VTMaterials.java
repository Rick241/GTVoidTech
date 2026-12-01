package ricky.ceu.gtvoidtech.api.unification.material;

import gregtech.api.unification.material.Material;
import gregtech.common.items.MetaItems;

import ricky.ceu.gtvoidtech.api.GTApi;
import ricky.ceu.gtvoidtech.api.ore.VTOrePrefix;
import ricky.ceu.gtvoidtech.api.unification.material.materials.VTMatBaseElementMaterials;
import ricky.ceu.gtvoidtech.api.unification.material.materials.VTNewUniqMaterials;
import ricky.ceu.gtvoidtech.api.unification.material.materials.VTSecondaryMaterials;
import ricky.ceu.gtvoidtech.api.unification.modifiedproperties.VTMaterialExtraFlags;
import ricky.ceu.gtvoidtech.api.unification.modifiedproperties.VTModifyProperties;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;

public class VTMaterials {

    public static int id = VTConfigHolder.startIDs.customMaterialId;




    public static Material HiPressureAir;
    public static Material LiquidCarbon;
    public static Material HiPressureArgon;
    public static Material DirtyArgon;
    public static Material SiliconCarbide;
    public static Material GalliumNitride;
    public static Material GrapheneOxide;
    public static Material Ethylanthraquinone;
    public static Material vda;
    public static Material bedrock_dust;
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


    //==============Жидкости==================
    public static Material Silane;
    public static Material Trimethylgallium;

    public static void init() {
        MetaItems.addOrePrefix(VTOrePrefix.vt_nanites);

        VTMatBaseElementMaterials.register();
        VTNewUniqMaterials.register();
        VTSecondaryMaterials.register();
    }

    public static void initChanges() {
        VTModifyProperties.init();
        VTMaterialExtraFlags.init();
    }

    public static void initLateChangers() {
        VTModifyProperties.initLate();
    }
}
