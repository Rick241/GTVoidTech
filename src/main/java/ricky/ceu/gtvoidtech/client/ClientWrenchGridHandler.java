package ricky.ceu.gtvoidtech.client;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import org.lwjgl.opengl.GL11;

import gregtech.api.items.toolitem.ToolClasses;

import ricky.ceu.gtvoidtech.common.block.blocks.BlockRotatableTierCasing;

@Mod.EventBusSubscriber(modid = "gtvoidtech", value = Side.CLIENT)
public class ClientWrenchGridHandler {

    @SubscribeEvent
    public static void onDrawBlockHighlight(DrawBlockHighlightEvent event) {
        RayTraceResult target = event.getTarget();
        if (target == null || target.typeOfHit != RayTraceResult.Type.BLOCK || target.sideHit == null) {
            return;
        }

        EntityPlayer player = event.getPlayer();
        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty() || !held.getItem().getToolClasses(held).contains(ToolClasses.WRENCH)) {
            return;
        }

        BlockPos pos = target.getBlockPos();
        IBlockState state = player.world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockRotatableTierCasing)) {
            return;
        }

        TileEntity te = player.world.getTileEntity(pos);
        EnumFacing blockFacing = (te instanceof BlockRotatableTierCasing.TileFacing) ?
                ((BlockRotatableTierCasing.TileFacing) te).getFacing() : EnumFacing.NORTH;

        // 1. Рисуем сетку 3x3
        drawWrenchGrid(player, pos, target.sideHit, event.getPartialTicks());

        // 2. Рисуем текст стороны на наведённой грани
        drawFacingText(player, pos, target.sideHit, blockFacing, event.getPartialTicks());
    }

    private static String getSideLabel(EnumFacing hitSide, EnumFacing blockFacing) {
        if (hitSide == EnumFacing.UP) return "TOP (" + blockFacing.getName().toUpperCase() + ")";
        if (hitSide == EnumFacing.DOWN) return "BOTTOM";
        if (hitSide == blockFacing) return "FRONT";
        if (hitSide == blockFacing.getOpposite()) return "BACK";
        if (hitSide == blockFacing.rotateY()) return "LEFT";
        if (hitSide == blockFacing.rotateYCCW()) return "RIGHT";
        return hitSide.getName().toUpperCase();
    }

    private static void drawFacingText(EntityPlayer player, BlockPos pos, EnumFacing side, EnumFacing blockFacing,
                                       float partialTicks) {
        double dx = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks;
        double dy = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks;
        double dz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks;

        double x = pos.getX() - dx + 0.5 + side.getXOffset() * 0.51;
        double y = pos.getY() - dy + 0.5 + side.getYOffset() * 0.51;
        double z = pos.getZ() - dz + 0.5 + side.getZOffset() * 0.51;

        String label = getSideLabel(side, blockFacing);
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);

        switch (side) {
            case NORTH:
                GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                break;
            case SOUTH:
                break;
            case WEST:
                GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
                break;
            case EAST:
                GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
                break;
            case UP:
                GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case DOWN:
                GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
                break;
        }

        float scale = 0.012F;
        GlStateManager.scale(scale, -scale, scale);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);

        int textWidth = font.getStringWidth(label);
        int color = label.equals("FRONT") ? 0x55FF55 : 0xFFFFFF;
        font.drawString(label, -textWidth / 2, -font.FONT_HEIGHT / 2, color);

        GlStateManager.depthMask(true);
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    private static void drawWrenchGrid(EntityPlayer player, BlockPos pos, EnumFacing side, float partialTicks) {
        double dx = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks;
        double dy = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks;
        double dz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks;

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.glLineWidth(2.0F);
        GlStateManager.disableTexture2D();
        GlStateManager.depthMask(false);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);

        double min = 0.0, max = 1.0, s1 = 0.25, s2 = 0.75, eps = 0.003;
        double x = pos.getX() - dx, y = pos.getY() - dy, z = pos.getZ() - dz;
        float r = 0.0F, g = 0.0F, b = 0.0F, a = 0.5F;

        switch (side) {
            case NORTH:
                addLine(buffer, x + s1, y + min, z - eps, x + s1, y + max, z - eps, r, g, b, a);
                addLine(buffer, x + s2, y + min, z - eps, x + s2, y + max, z - eps, r, g, b, a);
                addLine(buffer, x + min, y + s1, z - eps, x + max, y + s1, z - eps, r, g, b, a);
                addLine(buffer, x + min, y + s2, z - eps, x + max, y + s2, z - eps, r, g, b, a);
                break;
            case SOUTH:
                addLine(buffer, x + s1, y + min, z + 1 + eps, x + s1, y + max, z + 1 + eps, r, g, b, a);
                addLine(buffer, x + s2, y + min, z + 1 + eps, x + s2, y + max, z + 1 + eps, r, g, b, a);
                addLine(buffer, x + min, y + s1, z + 1 + eps, x + max, y + s1, z + 1 + eps, r, g, b, a);
                addLine(buffer, x + min, y + s2, z + 1 + eps, x + max, y + s2, z + 1 + eps, r, g, b, a);
                break;
            case WEST:
                addLine(buffer, x - eps, y + min, z + s1, x - eps, y + max, z + s1, r, g, b, a);
                addLine(buffer, x - eps, y + min, z + s2, x - eps, y + max, z + s2, r, g, b, a);
                addLine(buffer, x - eps, y + s1, z + min, x - eps, y + s1, z + max, r, g, b, a);
                addLine(buffer, x - eps, y + s2, z + min, x - eps, y + s2, z + max, r, g, b, a);
                break;
            case EAST:
                addLine(buffer, x + 1 + eps, y + min, z + s1, x + 1 + eps, y + max, z + s1, r, g, b, a);
                addLine(buffer, x + 1 + eps, y + min, z + s2, x + 1 + eps, y + max, z + s2, r, g, b, a);
                addLine(buffer, x + 1 + eps, y + s1, z + min, x + 1 + eps, y + s1, z + max, r, g, b, a);
                addLine(buffer, x + 1 + eps, y + s2, z + min, x + 1 + eps, y + s2, z + max, r, g, b, a);
                break;
            case DOWN:
                addLine(buffer, x + s1, y - eps, z + min, x + s1, y - eps, z + max, r, g, b, a);
                addLine(buffer, x + s2, y - eps, z + min, x + s2, y - eps, z + max, r, g, b, a);
                addLine(buffer, x + min, y - eps, z + s1, x + max, y - eps, z + s1, r, g, b, a);
                addLine(buffer, x + min, y - eps, z + s2, x + max, y - eps, z + s2, r, g, b, a);
                break;
            case UP:
                addLine(buffer, x + s1, y + 1 + eps, z + min, x + s1, y + 1 + eps, z + max, r, g, b, a);
                addLine(buffer, x + s2, y + 1 + eps, z + min, x + s2, y + 1 + eps, z + max, r, g, b, a);
                addLine(buffer, x + min, y + 1 + eps, z + s1, x + max, y + 1 + eps, z + s1, r, g, b, a);
                addLine(buffer, x + min, y + 1 + eps, z + s2, x + max, y + 1 + eps, z + s2, r, g, b, a);
                break;
        }

        tessellator.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    private static void addLine(BufferBuilder buffer, double x1, double y1, double z1, double x2, double y2, double z2,
                                float r, float g, float b, float a) {
        buffer.pos(x1, y1, z1).color(r, g, b, a).endVertex();
        buffer.pos(x2, y2, z2).color(r, g, b, a).endVertex();
    }
}
