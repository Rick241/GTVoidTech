package ricky.ceu.gtvoidtech.client.renderer;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.util.vector.Matrix4f;

import ricky.ceu.gtvoidtech.common.tileentity.TileEntityBlackHole;

@SideOnly(Side.CLIENT)
public class BlackHoleLightRenderer {

    private static int lightShader = -1;
    private static int depthTex = -1;
    private static int lastW = -1;
    private static int lastH = -1;

    private static final FloatBuffer MODELVIEW = BufferUtils.createFloatBuffer(16);
    private static final FloatBuffer PROJECTION = BufferUtils.createFloatBuffer(16);
    private static final FloatBuffer INV_MATRIX_BUF = BufferUtils.createFloatBuffer(16);

    private static final Matrix4f MV_MAT = new Matrix4f();
    private static final Matrix4f PROJ_MAT = new Matrix4f();
    private static final Matrix4f VP_MAT = new Matrix4f();

    public static void renderLights(Minecraft mc, float partialTicks) {
        Entity view = mc.getRenderViewEntity();
        if (mc.world == null || view == null) return;

        initShader();
        if (lightShader <= 0) return;

        double camX = view.lastTickPosX + (view.posX - view.lastTickPosX) * partialTicks;
        double camY = view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks + view.getEyeHeight();
        double camZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * partialTicks;

        // Собираем матрицы для восстановления 3D-координат из глубины
        MODELVIEW.clear();
        PROJECTION.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MODELVIEW);
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, PROJECTION);

        MV_MAT.load(MODELVIEW);
        PROJ_MAT.load(PROJECTION);
        Matrix4f.mul(PROJ_MAT, MV_MAT, VP_MAT);
        Matrix4f.invert(VP_MAT, VP_MAT);

        INV_MATRIX_BUF.clear();
        VP_MAT.store(INV_MATRIX_BUF);
        INV_MATRIX_BUF.flip();

        int w = mc.displayWidth;
        int h = mc.displayHeight;
        copyDepthBuffer(w, h);

        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        // Аддитивное сложение: прибавляет тёплый свет прямо к текстурам стен и пола камеры
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);

        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GlStateManager.bindTexture(depthTex);

        GL20.glUseProgram(lightShader);
        GL20.glUniform1i(GL20.glGetUniformLocation(lightShader, "u_DepthTex"), 0);
        GL20.glUniformMatrix4(GL20.glGetUniformLocation(lightShader, "u_InvProjView"), false, INV_MATRIX_BUF);

        int locPos = GL20.glGetUniformLocation(lightShader, "u_LightRelPos");
        int locRad = GL20.glGetUniformLocation(lightShader, "u_LightRadius");
        int locCol = GL20.glGetUniformLocation(lightShader, "u_LightColor");
        int locInt = GL20.glGetUniformLocation(lightShader, "u_Intensity");

        for (TileEntity te : mc.world.loadedTileEntityList) {
            if (te instanceof TileEntityBlackHole && !te.isInvalid()) {
                TileEntityBlackHole bh = (TileEntityBlackHole) te;
                if (!bh.isHoleFormed()) continue;
                float scale = bh.getInterpolatedScale(partialTicks);
                if (scale <= 0.01F) continue;

                // Позиция чёрной дыры относительно камеры (с учётом eyeHeight для корректного сопряжения с ModelView)
                float dx = (float) (bh.getPos().getX() + 0.5 - camX);
                float dy = (float) (bh.getPos().getY() + 0.5 -
                        (view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks));
                float dz = (float) (bh.getPos().getZ() + 0.5 - camZ);

                // Если игрок дальше 45 блоков от дыры — пропускаем
                if (dx * dx + dy * dy + dz * dz > 2025.0F) continue;

                // Радиус освещения 18 блоков покрывает всю камеру реактора (R=15)
                float radius = 24.0F + scale * 2.5F;
                float intensity = 32.00F + Math.min(0.85F, scale * 0.25F);

                GL20.glUniform3f(locPos, dx, dy, dz);
                GL20.glUniform1f(locRad, radius);
                GL20.glUniform3f(locCol, 1.0F, 0.62F, 0.22F);
                GL20.glUniform1f(locInt, intensity);

                drawFullscreenQuad();
            }
        }

        GL20.glUseProgram(0);
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableLighting();
    }

    private static void drawFullscreenQuad() {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buf.pos(-1.0, -1.0, 0.0).tex(0.0, 0.0).endVertex();
        buf.pos(1.0, -1.0, 0.0).tex(1.0, 0.0).endVertex();
        buf.pos(1.0, 1.0, 0.0).tex(1.0, 1.0).endVertex();
        buf.pos(-1.0, 1.0, 0.0).tex(0.0, 1.0).endVertex();
        tess.draw();
    }

    private static void copyDepthBuffer(int w, int h) {
        if (depthTex == -1) {
            depthTex = GL11.glGenTextures();
        }
        GlStateManager.bindTexture(depthTex);
        if (w != lastW || h != lastH) {
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL14.GL_DEPTH_COMPONENT24, w, h, 0, GL11.GL_DEPTH_COMPONENT,
                    GL11.GL_FLOAT, (java.nio.ByteBuffer) null);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
            lastW = w;
            lastH = h;
        }
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, w, h);
    }

    private static void initShader() {
        if (lightShader != -1) return;
        try {
            int vert = compileShader(GL20.GL_VERTEX_SHADER,
                    new ResourceLocation("gtvoidtech", "shaders/bh_light.vert"));
            int frag = compileShader(GL20.GL_FRAGMENT_SHADER,
                    new ResourceLocation("gtvoidtech", "shaders/bh_light.frag"));

            lightShader = GL20.glCreateProgram();
            GL20.glAttachShader(lightShader, vert);
            GL20.glAttachShader(lightShader, frag);
            GL20.glLinkProgram(lightShader);

            if (GL20.glGetProgrami(lightShader, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
                System.err
                        .println("GTVoidTech Light Shader Link Error: " + GL20.glGetProgramInfoLog(lightShader, 1024));
                lightShader = 0;
            }
            GL20.glDeleteShader(vert);
            GL20.glDeleteShader(frag);
        } catch (Exception e) {
            e.printStackTrace();
            lightShader = 0;
        }
    }

    private static int compileShader(int type, ResourceLocation loc) throws Exception {
        InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(loc).getInputStream();
        String source;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            source = reader.lines().collect(Collectors.joining("\n"));
        }
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException("Shader compile error (" + loc + "): " + GL20.glGetShaderInfoLog(shader, 1024));
        }
        return shader;
    }
}
