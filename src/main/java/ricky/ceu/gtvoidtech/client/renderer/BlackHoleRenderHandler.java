package ricky.ceu.gtvoidtech.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import ricky.ceu.gtvoidtech.common.tileentity.TileEntityBlackHole;

@Mod.EventBusSubscriber(modid = "gtvoidtech", value = Side.CLIENT)
public class BlackHoleRenderHandler {

    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.getRenderViewEntity() == null) return;

        Entity viewEntity = mc.getRenderViewEntity();
        float partialTicks = event.getPartialTicks();

        double camX = viewEntity.lastTickPosX + (viewEntity.posX - viewEntity.lastTickPosX) * partialTicks;
        double camY = viewEntity.lastTickPosY + (viewEntity.posY - viewEntity.lastTickPosY) * partialTicks;
        double camZ = viewEntity.lastTickPosZ + (viewEntity.posZ - viewEntity.lastTickPosZ) * partialTicks;

        BlackHoleLightRenderer.renderLights(mc, partialTicks);

        for (TileEntity te : mc.world.loadedTileEntityList) {
            if (te instanceof TileEntityBlackHole && !te.isInvalid()) {
                double x = te.getPos().getX() - camX;
                double y = te.getPos().getY() - camY;
                double z = te.getPos().getZ() - camZ;

                TESRBlackHole.renderBlackHole((TileEntityBlackHole) te, x, y, z, partialTicks);
            }
        }
    }
}
