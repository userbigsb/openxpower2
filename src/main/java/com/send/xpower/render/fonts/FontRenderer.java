package com.send.xpower.render.fonts;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;

public class FontRenderer {
    private final Font font;
    private final CharLocation[] charLocations;
    private final HashMap<String, CachedFont> cachedStrings = new HashMap<>();
    public int lineHeight = -1;
    private ResourceLocation textureLocation;
    private int textureWidth;
    private int textureHeight;
    private boolean initialized = false;

    public FontRenderer(Font font, int startChar, int stopChar) {
        this.font = font;
        this.charLocations = new CharLocation[stopChar];
        this.renderBitmap(startChar, stopChar);
        this.initialized = true;
    }

    // 修改1: drawString 参数改为 GuiGraphics，但实际上这个方法内部用的是 PoseStack 直接操作
    // 为了兼容，我们保留 PoseStack 参数，但改用新的渲染方式
    public void drawString(PoseStack poseStack, String text, float x, float y, int color) {
        if (this.initialized) {
            float f = 0.5F;
            float f1 = 1.0F / f;
            poseStack.pushPose();
            poseStack.scale(f, f, f);
            poseStack.translate((double) (x * 2.0F), (double) (y * 2.0F - 2.0F), 0.0);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, this.textureLocation);
            RenderSystem.setShaderColor(
                    (float) (color >> 16 & 0xFF) / 255.0F, (float) (color >> 8 & 0xFF) / 255.0F, (float) (color & 0xFF) / 255.0F, (float) (color >> 24 & 0xFF) / 255.0F
            );
            float f2 = 0.0F;
            CachedFont fontrenderer$cachedfont = this.cachedStrings.get(text);
            if (fontrenderer$cachedfont != null) {
                this.drawCachedString(poseStack, fontrenderer$cachedfont, f2);
                fontrenderer$cachedfont.lastUsage = System.currentTimeMillis();
                poseStack.popPose();
            } else {
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferbuilder = tesselator.getBuilder();
                bufferbuilder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

                for (char c0 : text.toCharArray()) {
                    if (c0 >= this.charLocations.length) {
                        // 修改2: BufferUploader.end -> BufferUploader.drawWithShader
                        BufferUploader.drawWithShader(bufferbuilder.end());
                        RenderSystem.enableBlend();
                        RenderSystem.defaultBlendFunc();
                        // 修改3: mc.font.draw -> mc.font.drawInBatch 或直接使用
                        MinecraftInstance.mc.font.drawInBatch(
                                String.valueOf(c0),                                     // 文本
                                f2 * f + 1.0F,                                          // x
                                2.0F,                                                   // y
                                color,                                                  // 颜色
                                false,                                                  // 阴影
                                poseStack.last().pose(),                                // 矩阵
                                MultiBufferSource.immediate(Tesselator.getInstance().getBuilder()), // 缓冲
                                net.minecraft.client.gui.Font.DisplayMode.NORMAL,                                // 显示模式
                                0,                                                      // 光照
                                0                                                       // 覆盖层
                        );
                        f2 += (float) MinecraftInstance.mc.font.width(String.valueOf(c0)) * f1;
                        RenderSystem.setShaderTexture(0, this.textureLocation);
                        RenderSystem.setShaderColor(
                                (float) (color >> 16 & 0xFF) / 255.0F,
                                (float) (color >> 8 & 0xFF) / 255.0F,
                                (float) (color & 0xFF) / 255.0F,
                                (float) (color >> 24 & 0xFF) / 255.0F
                        );
                        bufferbuilder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                    } else {
                        CharLocation fontrenderer$charlocation = this.charLocations[c0];
                        if (fontrenderer$charlocation != null) {
                            this.drawChar(bufferbuilder, fontrenderer$charlocation, f2, 0.0F);
                            f2 += (float) (fontrenderer$charlocation.width - 7);
                        }
                    }
                }

                // 修改4: BufferUploader.end -> BufferUploader.drawWithShader
                BufferUploader.drawWithShader(bufferbuilder.end());
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                this.cachedStrings.put(text, new CachedFont(text, color, f2, System.currentTimeMillis()));
                poseStack.popPose();
            }
        }
    }

    private void drawCachedString(PoseStack poseStack, CachedFont cached, float x) {
        float f = 0.5F;
        float f1 = 1.0F / f;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferbuilder = tesselator.getBuilder();
        bufferbuilder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        for (char c0 : cached.text.toCharArray()) {
            if (c0 >= this.charLocations.length) {
                BufferUploader.drawWithShader(bufferbuilder.end());
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                // 修改5: 使用 drawInBatch
                MinecraftInstance.mc.font.drawInBatch(
                        String.valueOf(c0),                                     // 1. 文本
                        x * f + 1.0F,                                           // 2. x
                        2.0F,                                                   // 3. y
                        cached.color,                                           // 4. 颜色
                        false,                                                  // 5. 阴影
                        poseStack.last().pose(),                                // 6. 矩阵
                        MultiBufferSource.immediate(Tesselator.getInstance().getBuilder()), // 7. 缓冲
                        net.minecraft.client.gui.Font.DisplayMode.NORMAL,                                // 8. 显示模式 (新增!)
                        0,                                                      // 9. 光照
                        0                                                       // 10. 覆盖层
                );
                x += (float) MinecraftInstance.mc.font.width(String.valueOf(c0)) * f1;
                RenderSystem.setShaderTexture(0, this.textureLocation);
                RenderSystem.setShaderColor(
                        (float) (cached.color >> 16 & 0xFF) / 255.0F,
                        (float) (cached.color >> 8 & 0xFF) / 255.0F,
                        (float) (cached.color & 0xFF) / 255.0F,
                        (float) (cached.color >> 24 & 0xFF) / 255.0F
                );
                bufferbuilder.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            } else {
                CharLocation fontrenderer$charlocation = this.charLocations[c0];
                if (fontrenderer$charlocation != null) {
                    this.drawChar(bufferbuilder, fontrenderer$charlocation, x, 0.0F);
                    x += (float) (fontrenderer$charlocation.width - 7);
                }
            }
        }

        BufferUploader.drawWithShader(bufferbuilder.end());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private void drawChar(BufferBuilder bufferBuilder, CharLocation charLocation, float x, float y) {
        float f = (float) charLocation.width;
        float f1 = (float) charLocation.height;
        float f2 = (float) charLocation.x;
        float f3 = (float) charLocation.y;
        float f4 = f2 / (float) this.textureWidth;
        float f5 = f3 / (float) this.textureHeight;
        float f6 = f / (float) this.textureWidth;
        float f7 = f1 / (float) this.textureHeight;
        bufferBuilder.vertex((double) x, (double) y, 0.0).uv(f4, f5).endVertex();
        bufferBuilder.vertex((double) x, (double) (y + f1), 0.0).uv(f4, f5 + f7).endVertex();
        bufferBuilder.vertex((double) (x + f), (double) (y + f1), 0.0).uv(f4 + f6, f5 + f7).endVertex();
        bufferBuilder.vertex((double) (x + f), (double) y, 0.0).uv(f4 + f6, f5).endVertex();
    }

    private void renderBitmap(int startChar, int stopChar) {
        BufferedImage[] abufferedimage = new BufferedImage[stopChar];
        int i = 0;
        int j = 0;
        int k = 0;

        for (int l = startChar; l < stopChar; l++) {
            BufferedImage bufferedimage = this.drawCharToImage((char) l);
            CharLocation fontrenderer$charlocation = new CharLocation(j, k, bufferedimage.getWidth(), bufferedimage.getHeight());
            if (fontrenderer$charlocation.height > this.lineHeight) {
                this.lineHeight = fontrenderer$charlocation.height;
            }

            if (fontrenderer$charlocation.height > i) {
                i = fontrenderer$charlocation.height;
            }

            this.charLocations[l] = fontrenderer$charlocation;
            abufferedimage[l] = bufferedimage;
            j += fontrenderer$charlocation.width;
            if (j > 2048) {
                if (j > this.textureWidth) {
                    this.textureWidth = j;
                }

                j = 0;
                k += i;
                i = 0;
            }
        }

        this.textureHeight = k + i;
        BufferedImage bufferedimage1 = new BufferedImage(this.textureWidth, this.textureHeight, 2);
        Graphics2D graphics2d = bufferedimage1.createGraphics();
        graphics2d.setFont(this.font);
        graphics2d.setColor(new Color(255, 255, 255, 0));
        graphics2d.fillRect(0, 0, this.textureWidth, this.textureHeight);
        graphics2d.setColor(Color.white);

        for (int i1 = startChar; i1 < stopChar; i1++) {
            if (abufferedimage[i1] != null && this.charLocations[i1] != null) {
                graphics2d.drawImage(abufferedimage[i1], this.charLocations[i1].x, this.charLocations[i1].y, null);
            }
        }

        NativeImage nativeimage = this.convertBufferedImageToNativeImage(bufferedimage1);
        DynamicTexture dynamictexture = new DynamicTexture(nativeimage);
        this.textureLocation = MinecraftInstance.mc.getTextureManager().register("font_texture", dynamictexture);
    }

    private NativeImage convertBufferedImageToNativeImage(BufferedImage bufferedImage) {
        NativeImage nativeimage = new NativeImage(bufferedImage.getWidth(), bufferedImage.getHeight(), true);

        for (int i = 0; i < bufferedImage.getWidth(); i++) {
            for (int j = 0; j < bufferedImage.getHeight(); j++) {
                nativeimage.setPixelRGBA(i, j, bufferedImage.getRGB(i, j));
            }
        }

        return nativeimage;
    }

    private BufferedImage drawCharToImage(char ch) {
        BufferedImage bufferedimage = new BufferedImage(1, 1, 2);
        Graphics2D graphics2d = bufferedimage.createGraphics();
        graphics2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics2d.setFont(this.font);
        FontMetrics fontmetrics = graphics2d.getFontMetrics();
        int i = fontmetrics.charWidth(ch) + 8;
        if (i <= 0) {
            i = 7;
        }

        int j = fontmetrics.getHeight() + 3;
        if (j <= 0) {
            j = this.font.getSize();
        }

        BufferedImage bufferedimage1 = new BufferedImage(i, j, 2);
        Graphics2D graphics2d1 = bufferedimage1.createGraphics();
        graphics2d1.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics2d1.setFont(this.font);
        graphics2d1.setColor(Color.WHITE);
        graphics2d1.drawString(String.valueOf(ch), 3, 1 + fontmetrics.getAscent());
        return bufferedimage1;
    }

    public int getStringWidth(String text) {
        int i = 0;

        for (char c0 : text.toCharArray()) {
            CharLocation fontrenderer$charlocation = this.charLocations[c0 < this.charLocations.length ? c0 : 3];
            if (fontrenderer$charlocation != null) {
                i += fontrenderer$charlocation.width - 7;
            }
        }

        return i / 2;
    }

    // 修改6: 需要添加 MultiBufferSource 导入
    // 在文件顶部添加: import net.minecraft.client.renderer.MultiBufferSource;

    private static class CachedFont {
        final String text;
        final int color;
        final float width;
        long lastUsage;

        CachedFont(String text, int color, float width, long lastUsage) {
            this.text = text;
            this.color = color;
            this.width = width;
            this.lastUsage = lastUsage;
        }
    }

    private static record CharLocation(int x, int y, int width, int height) {
    }
}