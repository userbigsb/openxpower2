package com.send.xpower.render.hud;

import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Target {
    private static final DecimalFormat decimalFormat = new DecimalFormat("##0.00", DecimalFormatSymbols.getInstance(Locale.ENGLISH));
    private static float easingHealth = 0.0F;
    private static LivingEntity lastTarget = null;
    private static long lastUpdateTime = 0L;

    // 修改: PoseStack -> GuiGraphics
    public static void drawTargetInfo(GuiGraphics guiGraphics, LivingEntity target) {
        float f = target.getHealth();
        float f1 = target.getMaxHealth();
        float f2 = f / f1;
        if (target != lastTarget) {
            lastTarget = target;
            easingHealth = f;
        } else {
            long i = System.currentTimeMillis() - lastUpdateTime;
            easingHealth = easingHealth + (f - easingHealth) * Math.min(1.0F, (float) i / 500.0F);
        }

        lastUpdateTime = System.currentTimeMillis();
        float f6 = (float) MinecraftInstance.mc.getWindow().getGuiScaledWidth() / 2.0F + 10.0F;
        float f3 = (float) MinecraftInstance.mc.getWindow().getGuiScaledHeight() / 2.0F - 60.0F;
        float f4 = 150.0F;
        float f5 = 60.0F;

        // 修改1: drawRect 改为 guiGraphics.fill (需要 GuiGraphics 版本)
        // 如果你有 RenderUtils.drawRect 的 GuiGraphics 版本，用那个
        // 这里直接用 guiGraphics.fill
        guiGraphics.fill(
                (int) f6,
                (int) f3,
                (int) (f6 + f4),
                (int) (f3 + f5),
                new Color(0, 0, 0, 130).getRGB()
        );

        // 修改2: font.drawShadow -> guiGraphics.drawString
        guiGraphics.drawString(
                MinecraftInstance.mc.font,
                target.getName().getString(),
                (int) (f6 + 40.0F),
                (int) (f3 + 5.0F),
                Color.WHITE.getRGB(),
                true  // 阴影
        );

        guiGraphics.drawString(
                MinecraftInstance.mc.font,
                "Health: " + decimalFormat.format((double) easingHealth) + " / " + decimalFormat.format((double) f1),
                (int) (f6 + 40.0F),
                (int) (f3 + 20.0F),
                Color.WHITE.getRGB(),
                true
        );

        // 修改3: 血条绘制
        int healthBarWidth = (int) (easingHealth / f1 * (f4 - 50.0F));
        int healthColor = new Color(
                Math.max(0, Math.min(255, (int) (255.0F * (1.0F - Math.max(0.0F, Math.min(1.0F, f2)))))),
                Math.max(0, Math.min(255, (int) (255.0F * Math.max(0.0F, Math.min(1.0F, f2))))),
                0
        ).getRGB();

        guiGraphics.fill(
                (int) (f6 + 40.0F),
                (int) (f3 + 35.0F),
                (int) (f6 + 40.0F + healthBarWidth),
                (int) (f3 + 45.0F),
                healthColor
        );

        guiGraphics.drawString(
                MinecraftInstance.mc.font,
                "Armor: " + target.getArmorValue(),
                (int) (f6 + 40.0F),
                (int) (f3 + 50.0F),
                Color.WHITE.getRGB(),
                true
        );
    }
}