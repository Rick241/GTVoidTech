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

/** FieldGen component casing LV–UV (Gregicality-style). getTier() on each type. */
public class VTBlockFieldGenCasing extends VariantBlock<VTBlockFieldGenCasing.CasingType> {

    public VTBlockFieldGenCasing() {
        super(Material.IRON);
        setTranslationKey("field_gen_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.FIELD_GEN_LV));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    public enum CasingType implements IStringSerializable {

        FIELD_GEN_LV("field_gen_lv", GTValues.LV),
        FIELD_GEN_MV("field_gen_mv", GTValues.MV),
        FIELD_GEN_HV("field_gen_hv", GTValues.HV),
        FIELD_GEN_EV("field_gen_ev", GTValues.EV),
        FIELD_GEN_IV("field_gen_iv", GTValues.IV),
        FIELD_GEN_LUV("field_gen_luv", GTValues.LuV),
        FIELD_GEN_ZPM("field_gen_zpm", GTValues.ZPM),
        FIELD_GEN_UV("field_gen_uv", GTValues.UV);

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
