package ricky.ceu.gtvoidtech.common.block.blocks;

import java.util.EnumSet;
import java.util.Set;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;

import gregtech.api.block.VariantBlock;

import ricky.ceu.gtvoidtech.api.GTApi;

public class VTBlockLargeMultiblockCasing extends VariantBlock<VTBlockLargeMultiblockCasing.CasingType> {

    public static final Set<CasingType> REGISTERED_TYPES = EnumSet.noneOf(CasingType.class);

    public VTBlockLargeMultiblockCasing() {
        super(Material.IRON);
        setTranslationKey("multiblock_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.BEDROCK_CRUSHER_CASING));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    public void getSubBlocks(@NotNull CreativeTabs tab, @NotNull NonNullList<ItemStack> list) {
        if (REGISTERED_TYPES.isEmpty()) {
            super.getSubBlocks(tab, list);
            return;
        }
        for (CasingType type : REGISTERED_TYPES) {
            list.add(getItemVariant(type));
        }
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean canRenderInLayer(@NotNull IBlockState state, @NotNull BlockRenderLayer layer) {
        return layer == BlockRenderLayer.CUTOUT_MIPPED;
    }

    public enum CasingType implements IStringSerializable {

        BEDROCK_CRUSHER_CASING("bedrock_crusher_casing", false, false),
        BEDROCK_COLLECTOR_CASING("bedrock_collector_casing", false, false),
        HOT_ISOSTATIC_PRESSURIZATION_CASING("hot_isostatic_pressurization_casing", false, false),
        AIR_COLLECTOR("air_collector", false, false),
        HSLA_STEEL_CASING("hsla_steel_casing", true, true),
        MARAGING_STEEL("maraging_steel", true, true),
        HASTELLOY_X_CASING("hastelloy_x_casing", true, true),
        ALUMINA_ISOLATING_CASING("alumina_isolating_casing", false, false),
        TRINIUM_CASING("trinium_casing", true, true),
        TRITANIUM_CASING("tritanium_casing", true, true),
        SPECTROMETER_CASING("spectrometer_casing", false, false),
        MAGNETIC_SECTOR_CASING("magnetic_sector_casing", false, false),
        BIO_REACTOR_CASING("bio_reactor_casing", true, true),
        VDA_CASING("vda_casing", true, true),
        HYPER_PLASMA_CASING("hyper_plasma_casing", false, false);

        private final String name;
        private final boolean hasQuality;
        private final boolean quality;

        CasingType(String name, boolean hasQuality, boolean quality) {
            this.name = name;
            this.hasQuality = hasQuality;
            this.quality = quality;
        }

        public boolean hasQuality() {
            return hasQuality;
        }

        public boolean isQuality() {
            return quality;
        }

        @Override
        public @NotNull String getName() {
            return this.name;
        }
    }
}
