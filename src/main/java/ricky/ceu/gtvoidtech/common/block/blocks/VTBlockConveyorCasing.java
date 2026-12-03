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

/** Conveyor component casing LV–UV (Gregicality-style). getTier() on each type. */
public class VTBlockConveyorCasing extends VariantBlock<VTBlockConveyorCasing.CasingType> {

    public VTBlockConveyorCasing() {
        super(Material.IRON);
        setTranslationKey("conveyor_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.CONVEYOR_LV));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    public enum CasingType implements IStringSerializable {

        CONVEYOR_LV("conveyor_lv", GTValues.LV),
        CONVEYOR_MV("conveyor_mv", GTValues.MV),
        CONVEYOR_HV("conveyor_hv", GTValues.HV),
        CONVEYOR_EV("conveyor_ev", GTValues.EV),
        CONVEYOR_IV("conveyor_iv", GTValues.IV),
        CONVEYOR_LUV("conveyor_luv", GTValues.LuV),
        CONVEYOR_ZPM("conveyor_zpm", GTValues.ZPM),
        CONVEYOR_UV("conveyor_uv", GTValues.UV);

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
