package com.send.xpower.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.awt.*;

public class RenderUtils extends MinecraftInstance {

    // 修改1: 删掉这个方法，1.20.1 中用不到，直接用 GuiGraphics.fill 代替
    // public static void drawRect(PoseStack poseStack, int x, int y, int width, int height, int color) { ... }

    public static Color getBlendedColor(int index, long currentTime, Color startColor, Color endColor) {
        long i = (currentTime + (long) index * 500L) % 3000L;
        float f = 0.5F * (1.0F + (float) Math.sin((Math.PI * 2) * (double) i / 3000.0));
        return new Color(
                (int) ((float) startColor.getRed() * (1.0F - f) + (float) endColor.getRed() * f),
                (int) ((float) startColor.getGreen() * (1.0F - f) + (float) endColor.getGreen() * f),
                (int) ((float) startColor.getBlue() * (1.0F - f) + (float) endColor.getBlue() * f),
                (int) ((float) startColor.getAlpha() * (1.0F - f) + (float) endColor.getAlpha() * f)
        );
    }

    // 修改2: drawRect 去掉 PoseStack 参数，直接用 Matrix4f
    public static void drawRect(PoseStack poseStack, float x, float y, float x2, float y2, int color) {
        int i = color >> 24 & 0xFF;
        int j = color >> 16 & 0xFF;
        int k = color >> 8 & 0xFF;
        int l = color & 0xFF;
        RenderSystem.enableBlend();
        //RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferbuilder = tesselator.getBuilder();
        Matrix4f matrix4f = poseStack.last().pose();
        bufferbuilder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferbuilder.vertex(matrix4f, x2, y, 0.0F).color(j, k, l, i).endVertex();
        bufferbuilder.vertex(matrix4f, x, y, 0.0F).color(j, k, l, i).endVertex();
        bufferbuilder.vertex(matrix4f, x, y2, 0.0F).color(j, k, l, i).endVertex();
        bufferbuilder.vertex(matrix4f, x2, y2, 0.0F).color(j, k, l, i).endVertex();
        BufferUploader.drawWithShader(bufferbuilder.end());
        //RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    // 修改3: drawImage 改用 GuiGraphics.blit
    public static void drawImage(GuiGraphics guiGraphics, ResourceLocation image, int x, int y, int width, int height) {
        guiGraphics.blit(image, x, y, 0, 0, width, height, width, height);
    }

    private static void setColor(Color color, float alpha) {
        RenderSystem.setShaderColor(
                (float) color.getRed() / 255.0F,
                (float) color.getGreen() / 255.0F,
                (float) color.getBlue() / 255.0F,
                color.getAlpha() != 255 ? (float) color.getAlpha() / 255.0F : alpha
        );
    }

    // 修改4: drawFilledBox 直接用 Matrix4f
    public static void drawFilledBox(PoseStack poseStack, AABB box) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferbuilder = tesselator.getBuilder();
        Matrix4f matrix4f = poseStack.last().pose();
        bufferbuilder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        BufferUploader.drawWithShader(bufferbuilder.end());
    }

    // 修改5: drawSelectionBoundingBox 直接用 Matrix4f
    private static void drawSelectionBoundingBox(PoseStack poseStack, AABB box) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferbuilder = tesselator.getBuilder();
        Matrix4f matrix4f = poseStack.last().pose();
        bufferbuilder.begin(Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        bufferbuilder.vertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
        BufferUploader.drawWithShader(bufferbuilder.end());
    }

    public static void drawLine(PoseStack poseStack, float x1, float y1, float x2, float y2, int color) {
        Matrix4f matrix4f = poseStack.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bufferbuilder = Tesselator.getInstance().getBuilder();
        bufferbuilder.begin(Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
        bufferbuilder.vertex(matrix4f, x1, y1, 0.0F).color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >> 24 & 0xFF).endVertex();
        bufferbuilder.vertex(matrix4f, x2, y2, 0.0F).color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >> 24 & 0xFF).endVertex();
        BufferUploader.drawWithShader(bufferbuilder.end());
    }

    public static void drawBlockBox(PoseStack poseStack, BlockPos blockPos, Color color, boolean outline) {
        if (blockPos != null && mc.level != null) {
            Camera camera = mc.getEntityRenderDispatcher().camera;
            double d0 = (double) blockPos.getX() - camera.getPosition().x();
            double d1 = (double) blockPos.getY() - camera.getPosition().y();
            double d2 = (double) blockPos.getZ() - camera.getPosition().z();
            BlockState blockstate = mc.level.getBlockState(blockPos);
            AABB aabb = blockstate.getShape(mc.level, blockPos).bounds().inflate(0.002F).move(d0, d1, d2);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            //RenderSystem.disableTexture();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            setColor(color, outline ? 0.101960786F : 0.13725491F);
            drawFilledBox(poseStack, aabb);
            if (outline) {
                RenderSystem.lineWidth(1.0F);
                RenderSystem.setShaderColor((float) color.getRed() / 255.0F, (float) color.getGreen() / 255.0F, (float) color.getBlue() / 255.0F, 1.0F);
                drawSelectionBoundingBox(poseStack, aabb);
            }

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            //RenderSystem.enableTexture();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }

    public static void drawEntityBox(PoseStack matrixStack, Entity entity, Color color) {
        EntityRenderDispatcher entityrenderdispatcher = mc.getEntityRenderDispatcher();
        double d0 = (double) mc.getFrameTime();
        Vec3 vec3 = entityrenderdispatcher.camera.getPosition();
        double d1 = entity.xOld + (entity.getX() - entity.xOld) * d0 - vec3.x();
        double d2 = entity.yOld + (entity.getY() - entity.yOld) * d0 - vec3.y();
        double d3 = entity.zOld + (entity.getZ() - entity.zOld) * d0 - vec3.z();
        AABB aabb = entity.getBoundingBox().move(-entity.getX() + d1, -entity.getY() + d2, -entity.getZ() + d3).inflate(0.05, 0.15, 0.05);
        RenderSystem.enableBlend();
        //RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        setColor(color, 0.1F);
        drawFilledBox(matrixStack, aabb);
        RenderSystem.depthMask(true);
        //RenderSystem.enableTexture();
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    public static void applyBlur(GuiGraphics guiGraphics, float x, float y, float width, float height) {
        guiGraphics.fill((int) x, (int) y, (int) (x + width), (int) (y + height), new Color(64, 64, 64, 127).getRGB());
    }
}