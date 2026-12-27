package ricky.ceu.gtvoidtech.common.event;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import gregtech.api.metatileentity.interfaces.IGregTechTileEntity;

import ricky.ceu.gtvoidtech.GTVoidTech;
import ricky.ceu.gtvoidtech.common.item.VTMetaItems;
import ricky.ceu.gtvoidtech.common.item.behaviors.AntimatterCellBehavior;
import ricky.ceu.gtvoidtech.common.metatileentities.hatch.MTEAntimatterHatch;

@Mod.EventBusSubscriber(modid = GTVoidTech.MODID)
public class AntimatterContainmentTickHandler {

    private static final int CHECK_INTERVAL_TICKS = 20; // Проверка 1 раз в секунду

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        World world = event.world;
        if (world == null || world.isRemote) return;
        if (world.getTotalWorldTime() % CHECK_INTERVAL_TICKS != 0) return;

        // Проверка выброшенных капсул (EntityItem) в загруженных чанках
        List<EntityItem> droppedItems = world.getEntities(
                net.minecraft.entity.item.EntityItem.class,
                item -> item != null && !item.isDead &&
                        VTMetaItems.ANTIMATTER_CONTAINMENT_CELL.isItemEqual(item.getItem()));

        for (net.minecraft.entity.item.EntityItem entityItem : droppedItems) {
            ItemStack stack = entityItem.getItem();
            if (AntimatterCellBehavior.getAntimatterAmount(stack) <= 0) continue;

            boolean detonated = AntimatterCellBehavior.tickDischarge(
                    world, stack, CHECK_INTERVAL_TICKS,
                    entityItem.posX, entityItem.posY + 0.25, entityItem.posZ, null);

            if (detonated) {
                entityItem.setDead();
            }
        }

        // Копируем список на случай, если взрыв разрушит соседние TileEntity в этом же тике
        List<TileEntity> loadedTiles = new ArrayList<>(world.loadedTileEntityList);
        for (TileEntity te : loadedTiles) {
            if (te == null || te.isInvalid()) continue;

            // Пропускаем MTEAntimatterHatch — у него своя подпитка от контроллера реактора
            if (te instanceof IGregTechTileEntity) {
                if (((IGregTechTileEntity) te).getMetaTileEntity() instanceof MTEAntimatterHatch) {
                    continue;
                }
            }

            if (!te.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) continue;
            IItemHandler handler = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (handler == null) continue;

            BlockPos pos = te.getPos();
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (stack.isEmpty() || !VTMetaItems.ANTIMATTER_CONTAINMENT_CELL.isItemEqual(stack)) continue;
                if (AntimatterCellBehavior.getAntimatterAmount(stack) <= 0) continue;

                boolean detonated = AntimatterCellBehavior.tickDischarge(
                        world, stack, CHECK_INTERVAL_TICKS,
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, null);

                if (detonated) {
                    handler.extractItem(slot, 1, false);
                    break;
                } else {
                    te.markDirty();
                }
            }
        }
    }
}
