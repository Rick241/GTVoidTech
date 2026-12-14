package ricky.ceu.gtvoidtech.common.block.blocks;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import ricky.ceu.gtvoidtech.common.tileentity.TileEntityBlackHole;

public class BlockBlackHole extends Block implements ITileEntityProvider {

    public BlockBlackHole() {
        super(Material.BARRIER);
        setTranslationKey("black_hole");
        setRegistryName("black_hole");
        setBlockUnbreakable();
        setResistance(6000000.0F);
        setLightLevel(1.0F); // Опционально: излучение света блоком
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.INVISIBLE; // Отключаем JSON-модель блока
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos) {
        return NULL_AABB; // Игрок может проходить сквозь блок (уберите, если нужна коллизия)
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityBlackHole();
    }
}
