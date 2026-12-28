package ricky.ceu.gtvoidtech.api.unification.material.materials;

import static gregtech.api.GTValues.*;
import static gregtech.api.unification.material.Materials.*;
import static gregtech.api.unification.material.info.MaterialFlags.*;
import static ricky.ceu.gtvoidtech.api.unification.VTElements.*;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.bedrock_light_fraction;
import static ricky.ceu.gtvoidtech.api.unification.material.VTMaterials.void_capture_gel;
import static ricky.ceu.gtvoidtech.api.unification.material.materials.VTMatBaseElementMaterials.*;
import static ricky.ceu.gtvoidtech.api.util.GTVoidTechUtil.vtid;

import gregtech.api.fluids.FluidBuilder;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.material.Materials;
import gregtech.api.unification.material.info.MaterialFlags;
import gregtech.api.unification.material.info.MaterialIconSet;
import gregtech.api.unification.material.properties.BlastProperty;

import ricky.ceu.gtvoidtech.api.unification.material.VTMaterials;
import ricky.ceu.gtvoidtech.common.VTConfigHolder;

public class VTNewUniqMaterials {

    public static int id = VTConfigHolder.startIDs.uniqMaterialId;

    public static void register() {
        VTMaterials.vda = new Material.Builder(id++, vtid("vda"))
                .dust(7)
                .iconSet(vda_icons)
                .color(0x101010)
                .element(vda)
                .build();

        bedrock_light_fraction = new Material.Builder(id++, vtid("bedrock_light_fraction"))
                .dust(7)
                .iconSet(bd_icons)
                .color(0x808080)
                .element(bd)
                .build();

        VTMaterials.bedrock_heavy_fraction = new Material.Builder(id++, vtid("bedrock_heavy_fraction"))
                .dust(7)
                .iconSet(bd_icons)
                .color(0x101010)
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
        VTMaterials.Antimatter = new Material.Builder(id++, vtid("antimatter"))
                .plasma(new FluidBuilder().temperature(100_000))
                .color(0xFF1A55)
                .build();

        VTMaterials.Baryonic_Bedrock_Alloy = new Material.Builder(id++, vtid("baryonic_bedrock_alloy"))
                .liquid(new FluidBuilder().temperature(10800))
                .dust()
                .ingot()
                .color(0x4A192C)
                .iconSet(MaterialIconSet.SHINY)
                .flags(EXT2_METAL) // Отдельным вызовом, т.к. это List<MaterialFlag>
                .flags(MaterialFlags.DISABLE_DECOMPOSITION, GENERATE_PLATE, GENERATE_ROD, GENERATE_RING,
                        GENERATE_ROUND, GENERATE_GEAR, GENERATE_SMALL_GEAR, GENERATE_ROTOR, GENERATE_FRAME, NO_SMELTING)
                .components(bedrock_light_fraction, 1, Tritanium, 1, Nickel, 1, Trinium, 1, Neutronium, 1, Borax, 1)
                .blast(b -> b
                        .temp(10800, BlastProperty.GasTier.HIGHEST)
                        .blastStats(VA[UEV], 16000)
                        .vacuumStats(VA[UHV], 4000))
                .build();

        VTMaterials.SpentLeadBlanket = new Material.Builder(id++, vtid("spent_lead_blanket"))
                .dust().fluid()
                .color(0x3B3347).iconSet(MaterialIconSet.DULL)
                .flags(DISABLE_DECOMPOSITION)
                .components(Lead, 4, Thorium, 1)
                .build();

        VTMaterials.TritiatedLithiumSlag = new Material.Builder(id++, vtid("tritiated_lithium_slag"))
                .dust().fluid()
                .color(0x8E5A7A).iconSet(MaterialIconSet.FINE)
                .flags(DISABLE_DECOMPOSITION)
                .components(Lithium, 4, Tritium, 1)
                .build();
    }
}
