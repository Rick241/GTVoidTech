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

/** Motor component casing LV–UV (Gregicality-style). getTier() on each type. */
public class VTBlockMotorCasing extends VariantBlock<VTBlockMotorCasing.CasingType> {

    public VTBlockMotorCasing() {
        super(Material.IRON);
        setTranslationKey("motor_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.MOTOR_LV));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    public enum CasingType implements IStringSerializable {

        MOTOR_LV("motor_lv", GTValues.LV),
        MOTOR_MV("motor_mv", GTValues.MV),
        MOTOR_HV("motor_hv", GTValues.HV),
        MOTOR_EV("motor_ev", GTValues.EV),
        MOTOR_IV("motor_iv", GTValues.IV),
        MOTOR_LUV("motor_luv", GTValues.LuV),
        MOTOR_ZPM("motor_zpm", GTValues.ZPM),
        MOTOR_UV("motor_uv", GTValues.UV);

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
