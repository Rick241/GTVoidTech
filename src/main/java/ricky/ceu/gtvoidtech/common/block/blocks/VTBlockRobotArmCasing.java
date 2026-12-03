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

/** RobotArm component casing LV–UV (Gregicality-style). getTier() on each type. */
public class VTBlockRobotArmCasing extends VariantBlock<VTBlockRobotArmCasing.CasingType> {

    public VTBlockRobotArmCasing() {
        super(Material.IRON);
        setTranslationKey("robot_arm_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.ROBOT_ARM_LV));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    public enum CasingType implements IStringSerializable {

        ROBOT_ARM_LV("robot_arm_lv", GTValues.LV),
        ROBOT_ARM_MV("robot_arm_mv", GTValues.MV),
        ROBOT_ARM_HV("robot_arm_hv", GTValues.HV),
        ROBOT_ARM_EV("robot_arm_ev", GTValues.EV),
        ROBOT_ARM_IV("robot_arm_iv", GTValues.IV),
        ROBOT_ARM_LUV("robot_arm_luv", GTValues.LuV),
        ROBOT_ARM_ZPM("robot_arm_zpm", GTValues.ZPM),
        ROBOT_ARM_UV("robot_arm_uv", GTValues.UV);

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
