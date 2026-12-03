package ricky.ceu.gtvoidtech.api;

import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import gregtech.api.GregTechAPI;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.unification.OreDictUnifier;
import gregtech.api.unification.material.Material;
import gregtech.api.unification.ore.OrePrefix;
import gregtech.api.util.BaseCreativeTab;

import ricky.ceu.gtvoidtech.GTVoidTech;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;
import ricky.ceu.gtvoidtech.common.metatileentities.VTMetaTileEntities;

public class GTApi {

    public static final BaseCreativeTab TAB_VT = new BaseCreativeTab(
            "gtvoidtech", () -> VTMetaItems.VOID_CORE.getStackForm(), false) {

        @Override
        @SideOnly(Side.CLIENT)
        public void displayAllRelevantItems(NonNullList<ItemStack> itemList) {
            // 1. Сначала добавляем все обычные предметы вашего мода (VTMetaItem, блоки и машины)
            super.displayAllRelevantItems(itemList);

            // 2. Проходим по всем материалам, зарегистрированным под вашим modid ("gtvoidtech")
            for (Material material : GregTechAPI.materialManager.getRegisteredMaterials()) {
                if (GTVoidTech.MODID.equals(material.getModid())) {
                    // Добавляем основные формы материала (слиток, пыль, пластина, самоцвет и т.д.)
                    for (OrePrefix prefix : new OrePrefix[] {
                            OrePrefix.dust,
                            OrePrefix.ingot,
                            OrePrefix.gem,
                            OrePrefix.plate,
                            OrePrefix.foil,
                            OrePrefix.stick,
                            OrePrefix.ring,
                            OrePrefix.gear,
                            OrePrefix.frameGt,
                            OrePrefix.wireFine,
                            OrePrefix.rotor
                    }) {
                        ItemStack stack = OreDictUnifier.get(prefix, material);
                        if (!stack.isEmpty()) {
                            itemList.add(stack);
                        }
                    }
                }
            }

            for (MetaTileEntity mte : new MetaTileEntity[] {
                    VTMetaTileEntities.BRONZE_MUFFLER,
                    VTMetaTileEntities.STEEL_MUFFLER,
                    VTMetaTileEntities.PATTERN_HATCH,
                    VTMetaTileEntities.BEDROCK_CRUSHER,
                    VTMetaTileEntities.PRESSURE_BOOSTER,
                    VTMetaTileEntities.HOT_ISOSTATIC_FURNACE,
                    VTMetaTileEntities.ADVANCED_CHEMICAL_REACTOR,
                    VTMetaTileEntities.ADVANCED_STEAM_BRONZE_OVEN
            }) {
                if (mte != null) {
                    itemList.add(mte.getStackForm());
                }
            }
        }
    };
}
