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
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.util.vector.Matrix4f;

import ricky.ceu.gtvoidtech.common.tileentity.TileEntityBlackHole;

@SideOnly(Side.CLIENT)
public class TESRBlackHole extends TileEntitySpecialRenderer<TileEntityBlackHole> {

    private static int shaderProgram = -1;
    private static int screenCopyTex = -1;
    private static int depthCopyTex = -1;
    private static int lastWidth = -1;
    private static int lastHeight = -1;

    private static final FloatBuffer MODELVIEW = BufferUtils.createFloatBuffer(16);
    private static final FloatBuffer PROJECTION = BufferUtils.createFloatBuffer(16);
    private static final FloatBuffer VP_BUF = BufferUtils.createFloatBuffer(16);
    private static final FloatBuffer INV_VP_BUF = BufferUtils.createFloatBuffer(16);

    private static final Matrix4f MV_MAT = new Matrix4f();
    private static final Matrix4f PROJ_MAT = new Matrix4f();
    private static final Matrix4f VP_MAT = new Matrix4f();
    private static final Matrix4f INV_VP_MAT = new Matrix4f();

    @Override
    public void render(TileEntityBlackHole te, double x, double y, double z, float partialTicks, int destroyStage,
                       float alpha) {}

    public static void renderBlackHole(TileEntityBlackHole te, double x, double y, double z, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity view = mc.getRenderViewEntity();
        if (view == null) return;

        initShaderIfNeeded();
        if (shaderProgram <= 0) return;

        float worldRelX = (float) (x + 0.5);
        float worldRelY = (float) (y + 0.5);
        float worldRelZ = (float) (z + 0.5);

        // Если игрок дальше 60 блоков — не рендерим
        if (worldRelX * worldRelX + worldRelY * worldRelY + worldRelZ * worldRelZ > 3600.0F) return;

        // 1. Энергетический щит (рисуется внутри камеры радиусом 11.5 блоков с полным сохранением OpenGL-атрибутов)
        if (te.isShieldActive()) {
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            GlStateManager.pushMatrix();
            GlStateManager.translate(worldRelX, worldRelY, worldRelZ);

            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            GlStateManager.enableDepth();
            GlStateManager.depthMask(false);
            GL11.glLineWidth(1.5F);

            float time = te.getWorld().getTotalWorldTime() + partialTicks;
            // Медленное вращение энергетической сферы щита
            GlStateManager.rotate(time * 0.35F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(15.0F, 1.0F, 0.0F, 0.2F);

            float pulse = 0.22F + 0.06F * (float) Math.sin(time * 0.12);
            drawShieldGrid(11.5F, 24, 32, 0.20F, 0.72F, 1.00F, pulse);

            GlStateManager.popMatrix();
            GL11.glPopAttrib();
            // Явно возвращаем белый цвет, чтобы рука игрока от первого лица не окрашивалась в синий!
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }

        if (!te.isHoleFormed()) return;

        float scale = te.getInterpolatedScale(partialTicks);
        if (scale <= 0.01F) return;

        // 2. Прямая и обратная матрицы вида-проекции
        MODELVIEW.clear();
        PROJECTION.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MODELVIEW);
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, PROJECTION);

        MV_MAT.load(MODELVIEW);
        PROJ_MAT.load(PROJECTION);
        Matrix4f.mul(PROJ_MAT, MV_MAT, VP_MAT);
        Matrix4f.invert(VP_MAT, INV_VP_MAT);

        VP_BUF.clear();
        VP_MAT.store(VP_BUF);
        VP_BUF.flip();

        INV_VP_BUF.clear();
        INV_VP_MAT.store(INV_VP_BUF);
        INV_VP_BUF.flip();

        // Выравниваем центр чёрной дыры строго по уровню глаз камеры (ось контроллера)
        float bhEyeRelX = worldRelX;
        float bhEyeRelY = worldRelY - view.getEyeHeight();
        float bhEyeRelZ = worldRelZ;

        int width = mc.displayWidth;
        int height = mc.displayHeight;
        copyScreenAndDepthTextures(width, height);

        GlStateManager.disableLighting();
        GlStateManager.disableAlpha();
        GlStateManager.disableDepth();
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);

        // Текстурный юнит 0: цвет экрана
        GlStateManager.setActiveTexture(GL13.GL_TEXTURE0);
        GlStateManager.enableTexture2D();
        GlStateManager.bindTexture(screenCopyTex);

        // Текстурный юнит 1: буфер глубины
        GlStateManager.setActiveTexture(GL13.GL_TEXTURE1);
        GlStateManager.enableTexture2D();
        GlStateManager.bindTexture(depthCopyTex);

        float maxRadius = 14.0F;

        GL20.glUseProgram(shaderProgram);
        GL20.glUniform1i(GL20.glGetUniformLocation(shaderProgram, "screenTex"), 0);
        GL20.glUniform1i(GL20.glGetUniformLocation(shaderProgram, "u_DepthTex"), 1);
        GL20.glUniform2f(GL20.glGetUniformLocation(shaderProgram, "screenSize"), (float) width, (float) height);
        GL20.glUniformMatrix4(GL20.glGetUniformLocation(shaderProgram, "u_ProjView"), false, VP_BUF);
        GL20.glUniformMatrix4(GL20.glGetUniformLocation(shaderProgram, "u_InvProjView"), false, INV_VP_BUF);
        GL20.glUniform3f(GL20.glGetUniformLocation(shaderProgram, "u_BlackHolePos"), bhEyeRelX, bhEyeRelY, bhEyeRelZ);
        GL20.glUniform1f(GL20.glGetUniformLocation(shaderProgram, "u_Scale"), scale);
        GL20.glUniform1f(GL20.glGetUniformLocation(shaderProgram, "u_BoxRadius"), maxRadius);
        GL20.glUniform1f(GL20.glGetUniformLocation(shaderProgram, "time"),
                (te.getWorld().getTotalWorldTime() + partialTicks) * 0.05F);

        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        buf.pos(-1.0, -1.0, 0.0).endVertex();
        buf.pos(1.0, -1.0, 0.0).endVertex();
        buf.pos(1.0, 1.0, 0.0).endVertex();
        buf.pos(-1.0, 1.0, 0.0).endVertex();
        tess.draw();

        GlStateManager.popMatrix();
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);

        GL20.glUseProgram(0);

        GlStateManager.setActiveTexture(GL13.GL_TEXTURE1);
        GlStateManager.bindTexture(0);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(GL13.GL_TEXTURE0);

        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void drawShieldGrid(float radius, int stacks, int slices, float r, float g, float b, float a) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);

        // Горизонтальные параллели (широты)
        for (int i = 1; i < stacks; i++) {
            double phi = Math.PI * i / stacks;
            float y = (float) (radius * Math.cos(phi));
            float ringR = (float) (radius * Math.sin(phi));

            for (int j = 0; j < slices; j++) {
                double theta1 = 2.0 * Math.PI * j / slices;
                double theta2 = 2.0 * Math.PI * (j + 1) / slices;

                buf.pos(ringR * Math.cos(theta1), y, ringR * Math.sin(theta1)).color(r, g, b, a).endVertex();
                buf.pos(ringR * Math.cos(theta2), y, ringR * Math.sin(theta2)).color(r, g, b, a).endVertex();
            }
        }

        // Вертикальные меридианы (долготы)
        for (int j = 0; j < slices; j++) {
            double theta = 2.0 * Math.PI * j / slices;
            float cosT = (float) Math.cos(theta);
            float sinT = (float) Math.sin(theta);

            for (int i = 0; i < stacks; i++) {
                double phi1 = Math.PI * i / stacks;
                double phi2 = Math.PI * (i + 1) / stacks;

                float r1 = (float) (radius * Math.sin(phi1));
                float y1 = (float) (radius * Math.cos(phi1));
                float r2 = (float) (radius * Math.sin(phi2));
                float y2 = (float) (radius * Math.cos(phi2));

                buf.pos(r1 * cosT, y1, r1 * sinT).color(r, g, b, a).endVertex();
                buf.pos(r2 * cosT, y2, r2 * sinT).color(r, g, b, a).endVertex();
            }
        }

        tess.draw();
    }

    private static void copyScreenAndDepthTextures(int width, int height) {
        if (screenCopyTex == -1) screenCopyTex = GL11.glGenTextures();
        if (depthCopyTex == -1) depthCopyTex = GL11.glGenTextures();

        boolean resized = (width != lastWidth || height != lastHeight);

        GlStateManager.bindTexture(screenCopyTex);
        if (resized) {
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0, GL11.GL_RGBA,
                    GL11.GL_UNSIGNED_BYTE, (java.nio.ByteBuffer) null);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
        }
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);

        GlStateManager.bindTexture(depthCopyTex);
        if (resized) {
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL14.GL_DEPTH_COMPONENT24, width, height, 0,
                    GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, (java.nio.ByteBuffer) null);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
            lastWidth = width;
            lastHeight = height;
        }
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
    }

    private static void initShaderIfNeeded() {
        if (shaderProgram != -1) return;
        try {
            int vert = compileShader(GL20.GL_VERTEX_SHADER,
                    new ResourceLocation("gtvoidtech", "shaders/black_hole_lens.vert"));
            int frag = compileShader(GL20.GL_FRAGMENT_SHADER,
                    new ResourceLocation("gtvoidtech", "shaders/black_hole_lens.frag"));
            shaderProgram = GL20.glCreateProgram();
            GL20.glAttachShader(shaderProgram, vert);
            GL20.glAttachShader(shaderProgram, frag);
            GL20.glLinkProgram(shaderProgram);
            if (GL20.glGetProgrami(shaderProgram, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
                System.err.println(
                        "GTVoidTech BlackHole Shader Link Error: " + GL20.glGetProgramInfoLog(shaderProgram, 1024));
                shaderProgram = 0;
            }
            GL20.glDeleteShader(vert);
            GL20.glDeleteShader(frag);
        } catch (Exception e) {
            e.printStackTrace();
            shaderProgram = 0;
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

    @Override
    public boolean isGlobalRenderer(TileEntityBlackHole te) {
        return true;
    }
}
