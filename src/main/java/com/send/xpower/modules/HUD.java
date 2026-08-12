package com.send.xpower.modules;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.Render2DEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.render.hud.Effects;
import com.send.xpower.render.hud.ModuleLists;
import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

import java.awt.*;
import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class HUD extends Module {
    public static final ListValue ButtonValue = new ListValue("Button", new String[]{"XPower", "Liquidbounce", "Minecraft"}, "XPower");
    private static final BoolValue NotificationValue = new BoolValue("Notification", true);
    private static final Queue<Notification> notifications = new ConcurrentLinkedQueue<>();
    public final BoolValue EffectsValue = new BoolValue("Effects", true);
    public final ListValue SoundValue = new ListValue("Sound", new String[]{"Minecraft", "Liquidbounce", "Liquidbounce2", "None"}, "Minecraft");
    public final BoolValue TagValue = new BoolValue("Tag", true);
    private final BoolValue ClientNameValue = new BoolValue("ClientName", true);
    private final BoolValue ModulesListValue = new BoolValue("ModulesList", true);
    private final BoolValue TargetValue = new BoolValue("Target", true);

    private static GuiGraphics guiGraphics = new GuiGraphics(Minecraft.getInstance(),MinecraftInstance.mc.renderBuffers().bufferSource());

    public HUD() {
        super("HUD", Category.Render);
        this.setState(true);
        this.addValue(ButtonValue);
        this.addValue(this.ClientNameValue);
        this.addValue(this.ModulesListValue);
        this.addValue(NotificationValue);
        this.addValue(this.EffectsValue);
        this.addValue(this.TargetValue);
        this.addValue(this.TagValue);
        this.addValue(this.SoundValue);
    }

    public static void addNotification(String title, String content, NotifyType type, int displayTime) {
        if (NotificationValue.get()) {
            notifications.add(new Notification(title, content, type, System.currentTimeMillis(), displayTime));
            if (notifications.size() > 20) {
                notifications.poll();
            }
        }
    }

    @EventTarget
    private void onRender2D(Render2DEvent event) {
        PoseStack posestack = new PoseStack();
        String s = "XPowerClient" + " " + "3.0";
        int i = mc.font.width(s);
        int j = mc.getWindow().getGuiScaledWidth();
        if (this.ClientNameValue.get() && j >= i + 4) {
            guiGraphics.drawString(MinecraftInstance.mc.font, s, (j - i - 4),  (mc.getWindow().getGuiScaledHeight() - 9 - 4), -1);
        }

        if (this.ModulesListValue.get()) {
            ModuleLists.drawModuleLists(new  GuiGraphics(Minecraft.getInstance(),MinecraftInstance.mc.renderBuffers().bufferSource()), j);
        }

        if (!notifications.isEmpty()) {
            long k = System.currentTimeMillis();
            int l = 0;
            Iterator<Notification> iterator = notifications.iterator();

            while (iterator.hasNext()) {
                Notification hud$notification = iterator.next();
                if (hud$notification.drawNotification(posestack, l, k)) {
                    iterator.remove();
                }

                if (++l >= 20) {
                    break;
                }
            }
        }

        if (this.EffectsValue.get()) {
            Effects.drawEffects(posestack);
        }

        LivingEntity livingentity = XPowerClient.moduleManager.getModule(Killaura.class).AllTarget;
        if (livingentity != null && this.TargetValue.get()) {
            com.send.xpower.render.hud.Target.drawTargetInfo(new  GuiGraphics(Minecraft.getInstance(),MinecraftInstance.mc.renderBuffers().bufferSource()), livingentity);
        }
    }

    public static enum NotifyType {
        SUCCESS,
        ERROR,
        WARNING,
        INFO;
    }

    private static record Notification(String title, String content, NotifyType type, long startTime, int displayTime) {
        private static final int ANIMATION_TIME = 350;

        boolean drawNotification(PoseStack poseStack, int index, long currentTime) {
            int i = Math.min(
                    Math.max(Math.max(MinecraftInstance.mc.font.width(this.title), MinecraftInstance.mc.font.width(this.content)) + 20, 120), 250
            );
            int j = MinecraftInstance.mc.getWindow().getGuiScaledWidth() - i - 35;
            int k = MinecraftInstance.mc.getWindow().getGuiScaledHeight() - (index + 1) * 60;
            long l = currentTime - this.startTime;
            double d0;
            if (l < 350L) {
                d0 = 1.0 - Math.pow(1.0 - (double) l / 350.0, 4.0);
            } else if (l < (long) (this.displayTime - 350)) {
                d0 = 1.0;
            } else {
                if (l >= (long) this.displayTime) {
                    return true;
                }

                double d1 = (double) (l - (long) (this.displayTime - 350)) / 350.0;
                d0 = 1.0 - d1 * d1 * d1 * d1;
            }

            poseStack.pushPose();
            poseStack.translate((double) j - (double) i * d0, (double) k, 0.0);
            RenderUtils.drawRect(poseStack, 0, 0, i, 40, new Color(0, 0, 0, 150).getRGB());
            guiGraphics.drawString(MinecraftInstance.mc.font, this.title, 10, 5, Color.WHITE.getRGB());
            guiGraphics.drawString(MinecraftInstance.mc.font, this.content, 10, 22, Color.LIGHT_GRAY.getRGB());
            int i1 = (int) ((double) i * Math.min(1.0, (double) l / (double) this.displayTime));
            RenderUtils.drawRect(poseStack, 0, 35, i1, 5, this.getColorForType(this.type));
            poseStack.popPose();
            return false;
        }

        private int getColorForType(NotifyType type) {
            return switch (type) {
                case SUCCESS -> new Color(65, 252, 65).getRGB();
                case ERROR -> new Color(226, 87, 76).getRGB();
                case WARNING -> new Color(253, 252, 126).getRGB();
                case INFO -> new Color(127, 174, 210).getRGB();
            };
        }
    }
}
