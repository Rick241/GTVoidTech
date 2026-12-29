package ricky.ceu.gtvoidtech.common.block.blocks;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;

import gregtech.api.block.VariantBlock;

import ricky.ceu.gtvoidtech.api.GTApi;

public class VTBlockUniqueCasings extends VariantBlock<VTBlockUniqueCasings.CasingType> {

    public static PropertyBool QUALITY;

    public VTBlockUniqueCasings() {
        super(Material.IRON);
        setTranslationKey("uniq_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.HYDRAULIC_PRESS).withProperty(QUALITY, false));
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
        int variantOrdinal = meta & 0x07;
        boolean quality = (meta & 0x08) != 0;
        CasingType[] values = CasingType.values();
        CasingType type = variantOrdinal < values.length ? values[variantOrdinal] : values[0];
        return getState(type).withProperty(QUALITY, type.usesQuality() && quality);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        CasingType type = getState(state);
        return type.ordinal() | ((type.usesQuality() && state.getValue(QUALITY)) ? 0x08 : 0);
    }

    @Override
    public void getSubBlocks(@NotNull CreativeTabs tab, @NotNull NonNullList<ItemStack> list) {
        for (CasingType type : CasingType.values()) {
            list.add(new ItemStack(this, 1, type.ordinal()));
            if (type.usesQuality()) {
                list.add(new ItemStack(this, 1, type.ordinal() | 0x08));
            }
        }
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing,
                                            float hitX, float hitY, float hitZ, int meta,
                                            EntityLivingBase placer) {
        return getStateFromMeta(meta);
    }

    @Override
    public void onBlockPlacedBy(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state,
                                @NotNull EntityLivingBase placer, @NotNull ItemStack stack) {
        super.onBlockPlacedBy(world, pos, state, placer, stack);
        boolean qMeta = (stack.getMetadata() & 0x08) != 0;
        boolean qNbt = stack.hasTagCompound() && stack.getTagCompound().getBoolean("Quality");
        boolean q = getState(state).usesQuality() && (qMeta || qNbt);
        world.setBlockState(pos, state.withProperty(QUALITY, q), 2);
    }

    @Override
    public @NotNull List<ItemStack> getDrops(IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state,
                                             int fortune) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this, 1, getMetaFromState(state)));
        return drops;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, @NotNull List<String> tooltip,
                               @NotNull ITooltipFlag flag) {
        int meta = stack.getMetadata();
        CasingType[] values = CasingType.values();
        int variantOrdinal = meta & 0x07;
        if (variantOrdinal >= values.length || !values[variantOrdinal].usesQuality()) return;
        boolean quality = (meta & 0x08) != 0;
        tooltip.add(quality ? TextFormatting.GREEN + I18n.format("gtvoidtech.tooltip.quality.good") :
                TextFormatting.GRAY + I18n.format("gtvoidtech.tooltip.quality.poor"));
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

        HYDRAULIC_PRESS("hydraulic_press", false),
        PRESS_PIPE("press_pipe", true);

        private final String name;
        private final boolean usesQuality;

        CasingType(String name, boolean usesQuality) {
            this.name = name;
            this.usesQuality = usesQuality;
        }

        public boolean usesQuality() {
            return usesQuality;
        }

        @Override
        public @NotNull String getName() {
            return this.name;
        }
    }
}
