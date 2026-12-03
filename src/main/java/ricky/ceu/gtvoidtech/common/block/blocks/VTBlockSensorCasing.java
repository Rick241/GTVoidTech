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

/** Sensor component casing LV–UV (Gregicality-style). getTier() on each type. */
public class VTBlockSensorCasing extends VariantBlock<VTBlockSensorCasing.CasingType> {

    public VTBlockSensorCasing() {
        super(Material.IRON);
        setTranslationKey("sensor_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.SENSOR_LV));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    public enum CasingType implements IStringSerializable {

        SENSOR_LV("sensor_lv", GTValues.LV),
        SENSOR_MV("sensor_mv", GTValues.MV),
        SENSOR_HV("sensor_hv", GTValues.HV),
        SENSOR_EV("sensor_ev", GTValues.EV),
        SENSOR_IV("sensor_iv", GTValues.IV),
        SENSOR_LUV("sensor_luv", GTValues.LuV),
        SENSOR_ZPM("sensor_zpm", GTValues.ZPM),
        SENSOR_UV("sensor_uv", GTValues.UV);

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
