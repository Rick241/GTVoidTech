package ricky.ceu.gtvoidtech.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ricky.ceu.gtvoidtech.common.item.armor.ItemHazmatArmor;
import ricky.ceu.gtvoidtech.common.potion.VTPotions; // ваш класс со ссылкой на эффект

import javax.annotation.Nullable;
import java.util.Random;

public class BlockAbrasiveCloud extends Block {

    public BlockAbrasiveCloud() {
        super(Material.AIR);
        setTranslationKey("gtvoidtech.abrasive_cloud");
        setTickRandomly(true);
        setLightOpacity(0);
    }

    // Блок полностью проходимый (нет коллизии)
    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    // Не рендерим твёрдую модель блока — только частицы
    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.INVISIBLE;
    }

    // Запускаем таймер исчезновения при появлении блока (300 тиков = 15 секунд)
    @Override
    public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state) {
        if (!worldIn.isRemote) {
            worldIn.scheduleUpdate(pos, this, 300);
        }
    }

    // Когда таймер истёк — облако рассеивается
    @Override
    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand) {
        if (!worldIn.isRemote) {
            worldIn.setBlockToAir(pos);
        }
    }

    // Когда игрок или моб заходит в облако — накладываем "бесконечный" эффект
    @Override
    public void onEntityCollision(World worldIn, BlockPos pos, IBlockState state, Entity entityIn) {
        if (!worldIn.isRemote && entityIn instanceof EntityLivingBase) {
            if (entityIn instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) entityIn;
                if (ItemHazmatArmor.isWearingFullHazmat(player)) {
                    if (player.ticksExisted % 20 == 0) {
                        ItemHazmatArmor.damageHazmatSuit(player, 1);
                    }
                    return; // Выходим, эффект не накладывается
                }
            }

            EntityLivingBase living = (EntityLivingBase) entityIn;
            if (!living.isPotionActive(VTPotions.ABRAZIVE_CLOUD_BLOCK)) {
                living.addPotionEffect(new PotionEffect(VTPotions.ABRAZIVE_CLOUD_BLOCK, Integer.MAX_VALUE, 0, false, true));
            }
        }
    }

    // Визуальные частицы облака на клиенте
    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand) {
        for (int i = 0; i < 6; i++) {
            double x = pos.getX() + rand.nextDouble();
            double y = pos.getY() + rand.nextDouble();
            double z = pos.getZ() + rand.nextDouble();
            worldIn.spawnParticle(EnumParticleTypes.SUSPENDED_DEPTH, x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }
}
