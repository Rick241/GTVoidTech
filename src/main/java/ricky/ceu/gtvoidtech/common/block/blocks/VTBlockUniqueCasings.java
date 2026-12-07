package ricky.ceu.gtvoidtech.common.block.blocks;

import java.util.List;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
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
import org.jetbrains.annotations.Nullable;

import gregtech.api.block.VariantBlock;

import ricky.ceu.gtvoidtech.api.GTApi;

public class VTBlockUniqueCasings extends VariantBlock<VTBlockUniqueCasings.CasingType> {

    public VTBlockUniqueCasings() {
        super(Material.IRON);
        setTranslationKey("uniq_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.HYDRAULIC_PRESS));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean canRenderInLayer(@NotNull IBlockState state, @NotNull BlockRenderLayer layer) {
        return layer == BlockRenderLayer.CUTOUT_MIPPED;
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        // meta = ordinal enum в VariantBlock
        int meta = stack.getMetadata();
        CasingType[] values = CasingType.values();
        if (meta < 0 || meta >= values.length) return;
        CasingType type = values[meta];
        if (!type.usesQuality()) return;

        int quality = 0;
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("Quality")) {
            quality = stack.getTagCompound().getInteger("Quality");
        }
        if (quality > 0) {
            tooltip.add(TextFormatting.GREEN + I18n.format("gtvoidtech.tooltip.quality.good", quality));
        } else {
            tooltip.add(TextFormatting.GRAY + I18n.format("gtvoidtech.tooltip.quality.poor"));
        }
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
