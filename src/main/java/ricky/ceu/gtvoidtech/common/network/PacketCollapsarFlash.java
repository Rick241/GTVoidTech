package ricky.ceu.gtvoidtech.common.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.lwjgl.opengl.GL11;

import io.netty.buffer.ByteBuf;

@Mod.EventBusSubscriber(modid = "gtvoidtech", value = Side.CLIENT)
public class PacketCollapsarFlash implements IMessage {

    private static float flashAlpha = 0.0F;

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<PacketCollapsarFlash, IMessage> {

        @Override
        public IMessage onMessage(PacketCollapsarFlash message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> flashAlpha = 1.0F);
            return null;
        }
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || flashAlpha <= 0.001F) return;

        ScaledResolution res = event.getResolution();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableAlpha();
        GlStateManager.disableDepth();

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        buf.pos(0, res.getScaledHeight(), 0).color(1.0F, 1.0F, 1.0F, flashAlpha).endVertex();
        buf.pos(res.getScaledWidth(), res.getScaledHeight(), 0).color(1.0F, 1.0F, 1.0F, flashAlpha).endVertex();
        buf.pos(res.getScaledWidth(), 0, 0).color(1.0F, 1.0F, 1.0F, flashAlpha).endVertex();
        buf.pos(0, 0, 0).color(1.0F, 1.0F, 1.0F, flashAlpha).endVertex();
        tess.draw();

        GlStateManager.enableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();

        // Плавное затухание белой вспышки за ~4 секунды
        flashAlpha = Math.max(0.0F, flashAlpha - 0.008F);
    }
}
