package ricky.ceu.gtvoidtech.common.item.behaviors;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import ricky.ceu.gtvoidtech.common.block.VTMetaBlocks;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;

@Mod.EventBusSubscriber(modid = "gtvoidtech") // убедитесь, что modid совпадает с вашим
public class AbrasiveDropBehavior {

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) {
            return;
        }

        World world = event.world;

        // Проходим по всем выброшенным предметам в мире
        for (EntityItem entityItem : world.getEntities(EntityItem.class, e -> !e.isDead && e.onGround)) {
            ItemStack stack = entityItem.getItem();

            // Проверяем, что это именно MACERATED_BEDROCK_DEBRIS
            if (!stack.isEmpty() && VTMetaItems.MACERATED_BEDROCK_DEBRIS.isItemEqual(stack)) {
                BlockPos pos = new BlockPos(entityItem.posX, entityItem.posY + 0.2, entityItem.posZ);

                if (world.isAirBlock(pos) || world.getBlockState(pos).getBlock().isReplaceable(world, pos)) {
                    world.setBlockState(pos, VTMetaBlocks.ABRAZIVE_CLOUD_BLOCK.getDefaultState());
                }

                world.playSound(null, pos, SoundEvents.BLOCK_SAND_BREAK, SoundCategory.BLOCKS, 1.0F, 0.6F);
                if (world instanceof WorldServer) {
                    ((WorldServer) world).spawnParticle(
                            EnumParticleTypes.SUSPENDED_DEPTH,
                            entityItem.posX, entityItem.posY + 0.3, entityItem.posZ,
                            40, 0.4, 0.3, 0.4, 0.0
                    );
                }

                entityItem.setDead();
            }
        }
    }
}
