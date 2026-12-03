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

/** Pump component casing LV–UV (Gregicality-style). getTier() on each type. */
public class VTBlockPumpCasing extends VariantBlock<VTBlockPumpCasing.CasingType> {

    public VTBlockPumpCasing() {
        super(Material.IRON);
        setTranslationKey("pump_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.PUMP_LV));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    public enum CasingType implements IStringSerializable {

        PUMP_LV("pump_lv", GTValues.LV),
        PUMP_MV("pump_mv", GTValues.MV),
        PUMP_HV("pump_hv", GTValues.HV),
        PUMP_EV("pump_ev", GTValues.EV),
        PUMP_IV("pump_iv", GTValues.IV),
        PUMP_LUV("pump_luv", GTValues.LuV),
        PUMP_ZPM("pump_zpm", GTValues.ZPM),
        PUMP_UV("pump_uv", GTValues.UV);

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
