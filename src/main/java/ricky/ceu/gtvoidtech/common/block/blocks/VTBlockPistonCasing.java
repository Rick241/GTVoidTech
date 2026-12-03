package ricky.ceu.gtvoidtech.common.block.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import org.jetbrains.annotations.NotNull;

import gregtech.api.GTValues;
import gregtech.api.block.VariantBlock;

import ricky.ceu.gtvoidtech.api.GTApi;

/** Piston component casing LV–UV (Gregicality-style). getTier() on each type. */
public class VTBlockPistonCasing extends VariantBlock<VTBlockPistonCasing.CasingType> {

    public VTBlockPistonCasing() {
        super(Material.IRON);
        setTranslationKey("piston_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.PISTON_LV));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    public enum CasingType implements IStringSerializable {

        PISTON_LV("piston_lv", GTValues.LV),
        PISTON_MV("piston_mv", GTValues.MV),
        PISTON_HV("piston_hv", GTValues.HV),
        PISTON_EV("piston_ev", GTValues.EV),
        PISTON_IV("piston_iv", GTValues.IV),
        PISTON_LUV("piston_luv", GTValues.LuV),
        PISTON_ZPM("piston_zpm", GTValues.ZPM),
        PISTON_UV("piston_uv", GTValues.UV);

        private final String name;
        private final int tier;

        CasingType(String name, int tier) {
            this.name = name;
            this.tier = tier;
        }

        @Override
        public @NotNull String getName() {
            return name;
        }

        public int getTier() {
            return tier;
        }
    }
}
