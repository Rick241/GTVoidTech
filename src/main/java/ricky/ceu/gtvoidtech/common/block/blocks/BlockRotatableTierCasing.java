package ricky.ceu.gtvoidtech.common.block.blocks;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import gregtech.api.GTValues;
import gregtech.api.block.VariantBlock;
import gregtech.api.items.toolitem.ToolClasses;
import gregtech.core.sound.GTSoundEvents;

public class BlockRotatableTierCasing extends VariantBlock<BlockRotatableTierCasing.CasingTier>
                                      implements ITileEntityProvider {

    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);

    public BlockRotatableTierCasing(String translationKey) {
        super(Material.IRON);
        this.setTranslationKey(translationKey);
        this.setHardness(5.0F);
        this.setResistance(10.0F);
        this.setSoundType(SoundType.METAL);
        this.setHarvestLevel(ToolClasses.WRENCH, 2);
        this.hasTileEntity = true;
        this.setDefaultState(this.getState(CasingTier.LV).withProperty(FACING, EnumFacing.NORTH));
    }

    @SuppressWarnings("deprecation")
    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        super.addInformation(stack, worldIn, tooltip, flagIn);

        CasingTier tier = getState(getStateFromMeta(stack.getMetadata()));
        int tierLevel = tier.getTier();

        tooltip.add(TextFormatting.GRAY + I18n.format("gtvoidtech.casing.tier", GTValues.VNF[tierLevel]));

        String keyBase = getTranslationKey().startsWith("tile.") ? getTranslationKey() : "tile." + getTranslationKey();
        String plus = net.minecraft.util.text.translation.I18n.translateToLocal(keyBase + ".tooltip.plus");
        String minus = net.minecraft.util.text.translation.I18n.translateToLocal(keyBase + ".tooltip.minus");

        tooltip.add(TextFormatting.GREEN + "+ " + plus);
        tooltip.add(TextFormatting.RED + "- " + minus);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        super.createBlockState();
        return new BlockStateContainer(this, this.VARIANT, FACING);
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos) {
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileFacing) {
            return state.withProperty(FACING, ((TileFacing) te).getFacing());
        }
        return state.withProperty(FACING, EnumFacing.NORTH);
    }

    @Override
    public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer,
                                ItemStack stack) {
        super.onBlockPlacedBy(worldIn, pos, state, placer, stack);
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileFacing) {
            // Поворачивает front face строго по направлению взгляда игрока
            ((TileFacing) te).setFacing(placer.getHorizontalFacing());
        }
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        ItemStack held = playerIn.getHeldItem(hand);
        if (!held.isEmpty() && held.getItem().getToolClasses(held).contains(ToolClasses.WRENCH)) {
            if (!worldIn.isRemote) {
                TileEntity te = worldIn.getTileEntity(pos);
                if (te instanceof TileFacing) {
                    EnumFacing current = ((TileFacing) te).getFacing();
                    EnumFacing targetFacing = getTargetFacingFromGrid(side, hitX, hitY, hitZ, playerIn);

                    // Поворачиваем и проигрываем звук только если направление реально изменилось (без цикличности)
                    if (targetFacing != null && targetFacing.getAxis().isHorizontal() && targetFacing != current) {
                        ((TileFacing) te).setFacing(targetFacing);
                        held.damageItem(1, playerIn);
                        worldIn.playSound(null, pos, GTSoundEvents.WRENCH_TOOL, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    }
                }
            }
            return true;
        }
        return false;
    }

    private EnumFacing getTargetFacingFromGrid(EnumFacing side, float hitX, float hitY, float hitZ,
                                               EntityPlayer player) {
        // На верхней и нижней гранях определяем направление по краям квадрата 3x3
        if (side == EnumFacing.UP || side == EnumFacing.DOWN) {
            boolean isCorner = (hitX < 0.25F || hitX > 0.75F) && (hitZ < 0.25F || hitZ > 0.75F);
            if (isCorner) {
                // Любой угол: поворачиваем FRONT назад (от взгляда игрока)
                return player.getHorizontalFacing();
            }
            if (hitZ < 0.25F) return EnumFacing.NORTH;
            if (hitZ > 0.75F) return EnumFacing.SOUTH;
            if (hitX < 0.25F) return EnumFacing.WEST;
            if (hitX > 0.75F) return EnumFacing.EAST;
            return player.getHorizontalFacing().getOpposite();
        }

        // Переводим координаты клика в u (слева направо от лица игрока, смотрящего на грань) и v (снизу вверх)
        float u = 0.5F;
        float v = hitY;

        switch (side) {
            case NORTH:
                u = 1.0F - hitX;
                break;
            case SOUTH:
                u = hitX;
                break;
            case WEST:
                u = hitZ;
                break;
            case EAST:
                u = 1.0F - hitZ;
                break;
        }

        boolean left = u < 0.25F;
        boolean right = u > 0.75F;
        boolean bottom = v < 0.25F;
        boolean top = v > 0.75F;

        // 1. Любой из 4 углов сетки -> FRONT поворачивается назад (от игрока, на противоположную грань)
        if ((left || right) && (top || bottom)) {
            return side.getOpposite();
        }

        // 2. Левый средний сектор -> FRONT смотрит влево от игрока
        if (left) {
            return side.rotateY();
        }

        // 3. Правый средний сектор -> FRONT смотрит вправо от игрока
        if (right) {
            return side.rotateYCCW();
        }

        // 4. Верхний или нижний средний сектор -> FRONT смотрит назад (на противоположную грань)
        if (top || bottom) {
            return side.getOpposite();
        }

        // 5. Центральный сектор -> FRONT смотрит прямо на игрока (на эту грань)
        return side;
    }

    @Override
    public boolean rotateBlock(World world, BlockPos pos, EnumFacing axis) {
        return false;
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileFacing();
    }

    @Override
    public boolean canCreatureSpawn(IBlockState state, IBlockAccess world, BlockPos pos,
                                    EntityLiving.SpawnPlacementType type) {
        return false;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    public enum CasingTier implements IStringSerializable {

        LV("lv", GTValues.LV),
        MV("mv", GTValues.MV),
        HV("hv", GTValues.HV),
        EV("ev", GTValues.EV),
        IV("iv", GTValues.IV),
        LuV("luv", GTValues.LuV),
        ZPM("zpm", GTValues.ZPM),
        UV("uv", GTValues.UV);

        private final String name;
        private final int tier;

        CasingTier(String name, int tier) {
            this.name = name;
            this.tier = tier;
        }

        @Override
        public String getName() {
            return name;
        }

        public int getTier() {
            return tier;
        }
    }

    public static class TileFacing extends TileEntity {

        private EnumFacing facing = EnumFacing.NORTH;

        public EnumFacing getFacing() {
            return facing;
        }

        public void setFacing(EnumFacing facing) {
            if (facing.getAxis().isHorizontal()) {
                this.facing = facing;
                markDirty();
                if (world != null) {
                    IBlockState state = world.getBlockState(pos);
                    world.notifyBlockUpdate(pos, state, state, 3);
                }
            }
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound compound) {
            super.writeToNBT(compound);
            compound.setByte("Facing", (byte) facing.getIndex());
            return compound;
        }

        @Override
        public void readFromNBT(NBTTagCompound compound) {
            super.readFromNBT(compound);
            EnumFacing f = EnumFacing.byIndex(compound.getByte("Facing"));
            this.facing = f.getAxis().isHorizontal() ? f : EnumFacing.NORTH;
        }

        @Nullable
        @Override
        public SPacketUpdateTileEntity getUpdatePacket() {
            return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
        }

        @Override
        public NBTTagCompound getUpdateTag() {
            return writeToNBT(new NBTTagCompound());
        }

        @Override
        public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
            readFromNBT(pkt.getNbtCompound());
            if (world != null) {
                world.markBlockRangeForRenderUpdate(pos, pos);
            }
        }
    }
}
