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

/** Emitter component casing LV–UV (Gregicality-style). getTier() on each type. */
public class VTBlockEmitterCasing extends VariantBlock<VTBlockEmitterCasing.CasingType> {

    public VTBlockEmitterCasing() {
        super(Material.IRON);
        setTranslationKey("emitter_casing");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CasingType.EMITTER_LV));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    public enum CasingType implements IStringSerializable {

        EMITTER_LV("emitter_lv", GTValues.LV),
        EMITTER_MV("emitter_mv", GTValues.MV),
        EMITTER_HV("emitter_hv", GTValues.HV),
        EMITTER_EV("emitter_ev", GTValues.EV),
        EMITTER_IV("emitter_iv", GTValues.IV),
        EMITTER_LUV("emitter_luv", GTValues.LuV),
        EMITTER_ZPM("emitter_zpm", GTValues.ZPM),
        EMITTER_UV("emitter_uv", GTValues.UV);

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
