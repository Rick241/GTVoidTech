package ricky.ceu.gtvoidtech.common.block.blocks;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;

import gregtech.api.block.VariantBlock;

import ricky.ceu.gtvoidtech.api.GTApi;

public class VTBlockQualityMultiblockCasing extends VariantBlock<VTBlockQualityMultiblockCasing.QualityCasingType> {

    public static PropertyBool QUALITY;

    public VTBlockQualityMultiblockCasing() {
        super(Material.IRON);
        setTranslationKey("quality_multiblock_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(QualityCasingType.HSLA_STEEL_CASING).withProperty(QUALITY, true));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    protected @NotNull BlockStateContainer createBlockState() {
        if (QUALITY == null) {
            QUALITY = PropertyBool.create("quality");
        }
        java.util.List<net.minecraft.block.properties.IProperty<?>> props = new java.util.ArrayList<>(
                super.createBlockState().getProperties());
        props.add(QUALITY);
        return new BlockStateContainer(this, props.toArray(new net.minecraft.block.properties.IProperty[0]));
    }

    @Override
    public @NotNull IBlockState getStateFromMeta(int meta) {
        QualityCasingType[] values = QualityCasingType.values();
        QualityCasingType type = (meta >= 0 && meta < values.length) ? values[meta] : values[0];
        return getState(type).withProperty(QUALITY, true);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return getState(state).ordinal();
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               @NotNull ITooltipFlag flag) {
        tooltip.add(TextFormatting.GREEN + I18n.format("gtvoidtech.tooltip.quality.good"));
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

    public enum QualityCasingType implements IStringSerializable {

        HSLA_STEEL_CASING("hsla_steel_casing"),
        MARAGING_STEEL("maraging_steel"),
        HASTELLOY_X_CASING("hastelloy_x_casing"),
        TRINIUM_CASING("trinium_casing"),
        TRITANIUM_CASING("tritanium_casing"),
        BIO_REACTOR_CASING("bio_reactor_casing"),
        VDA_CASING("vda_casing");

        private final String name;

        QualityCasingType(String name) {
            this.name = name;
        }

        @Override
        public @NotNull String getName() {
            return this.name;
        }

        @Nullable
        public static QualityCasingType byName(String name) {
            for (QualityCasingType type : values()) {
                if (type.name.equals(name)) {
                    return type;
                }
            }
            return null;
        }
    }
}
