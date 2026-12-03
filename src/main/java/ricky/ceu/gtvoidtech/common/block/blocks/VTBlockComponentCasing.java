package ricky.ceu.gtvoidtech.common.block.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import org.jetbrains.annotations.NotNull;

import gregtech.api.block.VariantBlock;

import ricky.ceu.gtvoidtech.api.GTApi;

/**
 * Component casings (Motor / Emitter / Sensor / ...) ported from Gregicality Legacy.
 * One block, variants = component × tier. Retexture via blockstate using
 * gregtech:blocks/casings/solid/component_block_{tier}.
 */
public class VTBlockComponentCasing extends VariantBlock<VTBlockComponentCasing.CasingType> {

    public VTBlockComponentCasing() {
        super(Material.IRON);
        setTranslationKey("component_casing");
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

        // Motor
        MOTOR_LV("motor_lv", 1),
        MOTOR_MV("motor_mv", 2),
        MOTOR_HV("motor_hv", 3),
        MOTOR_EV("motor_ev", 4),
        MOTOR_IV("motor_iv", 5),
        // Emitter
        EMITTER_LV("emitter_lv", 1),
        EMITTER_MV("emitter_mv", 2),
        EMITTER_HV("emitter_hv", 3),
        EMITTER_EV("emitter_ev", 4),
        EMITTER_IV("emitter_iv", 5),
        // Sensor
        SENSOR_LV("sensor_lv", 1),
        SENSOR_MV("sensor_mv", 2),
        SENSOR_HV("sensor_hv", 3),
        SENSOR_EV("sensor_ev", 4),
        SENSOR_IV("sensor_iv", 5);

        private final String name;
        private final int tier;

        CasingType(String name, int tier) {
            this.name = name;
            this.tier = tier;
        }

        public int getTier() {
            return tier;
        }

        @Override
        public @NotNull String getName() {
            return name;
        }
    }
}
