package com.ctxsss.virtual_ruler;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

final class MeasureRenderer {
    static void draw(WorldRenderContext context, BlockPos a, BlockPos b, boolean locked) {
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;
        Vec3d camera = context.camera().getPos();
        boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean write = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        int src = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
        int dst = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        int srcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
        int dstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        var shader = RenderSystem.getShader();
        matrices.push();
        try {
            // Keep vertices relative to A so sub-block offsets survive near the world border.
            matrices.translate(a.getX() - camera.x, a.getY() - camera.y, a.getZ() - camera.z);
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES,
                    VertexFormats.POSITION_COLOR);
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            box(buffer, matrix, new Box(BlockPos.ORIGIN).expand(0.002), 0xff39ff62);
            if (b != null) {
                BlockPos offset = b.subtract(a);
                Vec3d start = Vec3d.ofCenter(BlockPos.ORIGIN);
                Vec3d end = Vec3d.ofCenter(offset);
                int cyan = locked ? 0xff00deff : 0x99a3f5ff;
                box(buffer, matrix, new Box(offset).expand(0.002), cyan);
                line(buffer, matrix, start, end, cyan);
                Vec3d center = start.lerp(end, 0.5);
                box(buffer, matrix, new Box(center, center).expand(0.13), 0xffffc523);
            }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        } finally {
            matrices.pop();
            RenderSystem.setShader(() -> shader);
            RenderSystem.blendFuncSeparate(src, dst, srcAlpha, dstAlpha);
            if (!blend) RenderSystem.disableBlend();
            RenderSystem.depthMask(write);
            if (depth) RenderSystem.enableDepthTest();
        }
    }

    private static void box(BufferBuilder buffer, Matrix4f matrix, Box box, int color) {
        // Each corner connects only along axes where its coordinate is minimal.
        for (int i = 0; i < 8; i++) {
            Vec3d p = new Vec3d((i & 1) == 0 ? box.minX : box.maxX,
                    (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ);
            if ((i & 1) == 0) line(buffer, matrix, p, new Vec3d(box.maxX, p.y, p.z), color);
            if ((i & 2) == 0) line(buffer, matrix, p, new Vec3d(p.x, box.maxY, p.z), color);
            if ((i & 4) == 0) line(buffer, matrix, p, new Vec3d(p.x, p.y, box.maxZ), color);
        }
    }

    private static void line(BufferBuilder buffer, Matrix4f matrix, Vec3d p, Vec3d q, int color) {
        buffer.vertex(matrix, (float)p.x, (float)p.y, (float)p.z).color(color);
        buffer.vertex(matrix, (float)q.x, (float)q.y, (float)q.z).color(color);
    }
}
