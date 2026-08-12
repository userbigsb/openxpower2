package com.send.xpower.render.hud;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.api.module.Module;
import com.send.xpower.modules.CustomRGB;
import com.send.xpower.modules.HUD;
import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.RenderUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ModuleLists {
    public static void drawModuleLists(GuiGraphics poseStack, int screenWidth) {
        List<ModuleEntry> list = new ArrayList<>();

        for (Module module : MinecraftInstance.XPowerClient.moduleManager.moduleList()) {
            if (module.getState()) {
                String s = getFormattedModuleName(module);
                list.add(new ModuleEntry(s, MinecraftInstance.mc.font.width(s)));
            }
        }

        list.sort(Comparator.comparingInt(ModuleEntry::width).reversed());
        int k = 9;
        long l = System.currentTimeMillis();
        Color color = new Color(CustomRGB.StartRed.get(), CustomRGB.StartGreen.get(), CustomRGB.StartBlue.get(), CustomRGB.StartAlpha.get());
        Color color1 = new Color(CustomRGB.StopRed.get(), CustomRGB.StopGreen.get(), CustomRGB.StopBlue.get(), CustomRGB.StopAlpha.get());

        for (int i = 0; i < list.size(); i++) {
            ModuleEntry modulelists$moduleentry = list.get(i);
            Color color2 = RenderUtils.getBlendedColor(i, l, color, color1);
            float f = (float) (6 + i * (k + 2));
            if ((float) MinecraftInstance.mc.getWindow().getGuiScaledHeight() >= f + (float) k) {
                int j = modulelists$moduleentry.width();
                float f1 = (float) (screenWidth - 4 - j);
                RenderUtils.applyBlur(poseStack, f1 - 2.0F, f - 1.0F, (float) (j + 4), (float) (k + 2));
                RenderUtils.drawLine(poseStack.pose(), f1 - 2.0F, f - 1.0F, f1 + (float) j + 2.0F, f + (float) k + 1.0F, color2.getRGB());
                poseStack.drawString(MinecraftInstance.mc.font, modulelists$moduleentry.name(), (int) f1, (int) f, color2.getRGB());
            }
        }
    }

    private static String getFormattedModuleName(Module module) {
        StringBuilder stringbuilder = new StringBuilder(module.getName());
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(HUD.class).TagValue.get()) {
            String s = module.getTag();
            if (s != null) {
                stringbuilder.append(" ").append(ChatFormatting.GRAY).append("[").append(s).append(ChatFormatting.GRAY).append("]");
            }
        }

        return stringbuilder.toString();
    }

    private static record ModuleEntry(String name, int width) {
    }
}
