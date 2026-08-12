package com.send.xpower.render.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.awt.*;

public class Effects {
    private static GuiGraphics guiGraphics = new GuiGraphics(Minecraft.getInstance(),MinecraftInstance.mc.renderBuffers().bufferSource());
    
    public static void drawEffects(PoseStack poseStack) {
        int i = MinecraftInstance.mc.getWindow().getGuiScaledHeight();
        int j = MinecraftInstance.mc.player.getActiveEffects().size() * 40;
        int k = i / 2 - j / 2;

        for (MobEffectInstance mobeffectinstance : MinecraftInstance.mc.player.getActiveEffects()) {
            MobEffect mobeffect = mobeffectinstance.getEffect();
            String s = mobeffect.getDisplayName().getString();
            int l = mobeffectinstance.getAmplifier() + 1;
            int i1 = mobeffectinstance.getDuration();
            TextureAtlasSprite textureatlassprite = MinecraftInstance.mc.getMobEffectTextures().get(mobeffect);
            RenderSystem.setShaderTexture(0, textureatlassprite.atlasLocation());
            guiGraphics.blit(6, k + 11, 0, 18, 18, textureatlassprite);
            guiGraphics.fill( 5, k, 145, k + 1, new Color(255, 255, 255, 150).getRGB());
            guiGraphics.fill(5, k + 40 - 1, 145, k + 40, new Color(255, 255, 255, 150).getRGB());
            guiGraphics.fill( 5, k, 6, k + 40, new Color(255, 255, 255, 150).getRGB());
            guiGraphics.fill( 144, k, 145, k + 40, new Color(255, 255, 255, 150).getRGB());
            guiGraphics.drawString(MinecraftInstance.mc.font, s + " " + intToRoman(l), 30,  (k + 6), Color.WHITE.getRGB());
            guiGraphics.drawString(MinecraftInstance.mc.font, formatDuration(i1), 30, (k + 18), Color.GRAY.getRGB());
            int j1 = 100;
            int k1 = 7;
            float f = Math.max(0.0F, Math.min((float) i1 / 6000.0F, 1.0F));
            int l1 = (int) ((float) j1 * f);
            int i2 = new Color(50, 50, 50, 180).getRGB();
            int j2 = blendColors(new Color(0, 255, 0).getRGB(), new Color(255, 0, 0).getRGB(), 1.0F - f).getRGB();
            guiGraphics.fill( 30, k + 30, 30 + j1, k + 30 + k1, i2);
            guiGraphics.fill( 30, k + 30, 30 + l1, k + 30 + k1, j2);
            k += 40;
        }
    }

    private static Color blendColors(int color1, int color2, float ratio) {
        int i = (int) ((float) (color1 >> 16 & 0xFF) * (1.0F - ratio) + (float) (color2 >> 16 & 0xFF) * ratio);
        int j = (int) ((float) (color1 >> 8 & 0xFF) * (1.0F - ratio) + (float) (color2 >> 8 & 0xFF) * ratio);
        int k = (int) ((float) (color1 & 0xFF) * (1.0F - ratio) + (float) (color2 & 0xFF) * ratio);
        return new Color(i, j, k);
    }

    private static String intToRoman(int num) {
        int[] aint = new int[]{1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] astring = new String[]{"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder stringbuilder = new StringBuilder();

        for (int i = 0; i < aint.length && num > 0; i++) {
            while (aint[i] <= num) {
                num -= aint[i];
                stringbuilder.append(astring[i]);
            }
        }

        return stringbuilder.toString();
    }

    private static String formatDuration(int duration) {
        int i = duration / 20;
        int j = i / 60;
        i %= 60;
        return String.format("%d:%02d", j, i);
    }
}
