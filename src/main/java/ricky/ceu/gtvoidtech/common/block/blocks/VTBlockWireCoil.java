package ricky.ceu.gtvoidtech.common.block.blocks;

import java.util.List;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gregtech.api.block.IHeatingCoilBlockStats;
import gregtech.api.block.VariantActiveBlock;
import gregtech.api.block.VariantBlock;
import gregtech.client.utils.TooltipHelper;
import gregtech.common.metatileentities.multi.electric.MetaTileEntityMultiSmelter;

import ricky.ceu.gtvoidtech.api.GTApi;

public class VTBlockWireCoil extends VariantActiveBlock<VTBlockWireCoil.CoilType> {

    private static int temperature = 3000;

    public VTBlockWireCoil() {
        super(Material.IRON);
        setTranslationKey("vt_wire_coil");
        setHardness(5.0f);
        setResistance(10.0f);
        setSoundType(SoundType.METAL);
        setHarvestLevel("wrench", 2);
        setDefaultState(getState(CoilType.GRAPHITE_COIL));
        setCreativeTab(GTApi.TAB_VT);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(@NotNull ItemStack itemStack, @Nullable World worldIn, @NotNull List<String> lines,
                               @NotNull ITooltipFlag tooltipFlag) {
        super.addInformation(itemStack, worldIn, lines, tooltipFlag);

        VariantBlock<CoilType> itemBlock = this;
        IBlockState stackState = itemBlock.getStateFromMeta(itemStack.getMetadata());
        CoilType coilType = getState(stackState);

        lines.add(I18n.format("tile.wire_coil.tooltip_heat", coilType.coilTemperature));

        if (TooltipHelper.isShiftDown()) {
            int coilTier = coilType.getTier();
            lines.add(I18n.format("tile.wire_coil.tooltip_smelter"));
            lines.add(I18n.format("tile.wire_coil.tooltip_parallel_smelter", coilType.level * 32));
            int EUt = MetaTileEntityMultiSmelter.getEUtForParallel(
                    MetaTileEntityMultiSmelter.getMaxParallel(coilType.getLevel()), coilType.getEnergyDiscount());
            lines.add(I18n.format("tile.wire_coil.tooltip_energy_smelter", EUt));
            lines.add(I18n.format("tile.wire_coil.tooltip_pyro"));
            lines.add(I18n.format("tile.wire_coil.tooltip_speed_pyro", coilTier == 0 ? 75 : 50 * (coilTier + 1)));
            lines.add(I18n.format("tile.wire_coil.tooltip_cracking"));
            lines.add(I18n.format("tile.wire_coil.tooltip_energy_cracking", 100 - 10 * coilTier));
        } else {
            lines.add(I18n.format("tile.wire_coil.tooltip_extended_info"));
        }
    }

    @SideOnly(Side.CLIENT)
    public void onModelRegister() {
        Item item = Item.getItemFromBlock(this);
        ResourceLocation loc = getRegistryName();

        for (CoilType value : VALUES) {
            ModelResourceLocation inactive = new ModelResourceLocation(loc, "active=false,variant=" + value.getName());
            ModelResourceLocation active = new ModelResourceLocation(loc, "active=true,variant=" + value.getName());
            gregtech.client.model.ActiveVariantBlockBakedModel model = new gregtech.client.model.ActiveVariantBlockBakedModel(
                    inactive, active,
                    () -> gregtech.common.ConfigHolder.client.coilsActiveEmissiveTextures);

            int meta = getMetaFromState(getState(value));
            ModelLoader.setCustomModelResourceLocation(item, meta, inactive);
            ModelLoader.registerItemVariants(item, active);

            ModelLoader.setCustomStateMapper(this, b -> {
                java.util.Map<IBlockState, ModelResourceLocation> map = new java.util.HashMap<>();
                for (IBlockState s : b.getBlockState().getValidStates()) {
                    map.put(s, model.getModelLocation());
                }
                return map;
            });
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean canRenderInLayer(@NotNull IBlockState state, @NotNull BlockRenderLayer layer) {
        return layer == BlockRenderLayer.SOLID ||
                layer == gregtech.client.utils.BloomEffectUtil.getEffectiveBloomLayer();
    }

    @Override
    public boolean canCreatureSpawn(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos,
                                    @NotNull EntityLiving.SpawnPlacementType type) {
        return false;
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }

    /*
     * @SideOnly(Side.CLIENT)
     * 
     * @Override
     * public @NotNull BlockRenderLayer getRenderLayer() {
     * return BlockRenderLayer.SOLID;
     * }
     */
    public enum CoilType implements IStringSerializable, IHeatingCoilBlockStats {

        // Графитовая катушка: 3200 K, level = 2, energyDiscount = 2
        GRAPHITE_COIL("graphite_coil", VTBlockWireCoil.temperature, 2, 2, null);

        private final String name;
        private final int coilTemperature;
        private final int temperature; // Внутренняя переменная внутри enum
        private final int level;
        private final int energyDiscount;
        private final gregtech.api.unification.material.Material material;

        CoilType(String name, int coilTemperature, int level, int energyDiscount,
                 gregtech.api.unification.material.Material material) {
            this.name = name;
            this.coilTemperature = coilTemperature;
            this.temperature = coilTemperature;
            this.level = level;
            this.energyDiscount = energyDiscount;
            this.material = material;
        }

        @Override
        public @NotNull String getName() {
            return this.name;
        }

        public int getTemperature() {
            return this.temperature;
        }

        @Override
        public int getCoilTemperature() {
            return coilTemperature;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEnergyDiscount() {
            return energyDiscount;
        }

        @Override
        public int getTier() {
            return this.ordinal() + 1;
        }

        @Override
        public @Nullable gregtech.api.unification.material.Material getMaterial() {
            return material;
        }

        @Override
        public @NotNull String toString() {
            return getName();
        }
    }
}
