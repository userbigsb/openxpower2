package com.send.xpower.render.clickGUI.xpowerclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Frame {
    private final int width;
    private final int height;
    private final Category category;
    private final List<ModuleRenderer> renderers;
    private int x;
    private int y;
    private int dragX;
    private int dragY;
    private boolean dragging;
    private boolean extended;
    private float openAnimationProgress;
    private long lastToggleTime;
    private int scrollOffset = 0;
    private GuiGraphics guiGraphics = new GuiGraphics(Minecraft.getInstance(),Minecraft.getInstance().renderBuffers().bufferSource());

    public Frame(int x, int y, int width, int height, Category category) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.category = category;
        this.dragging = false;
        this.extended = false;
        this.renderers = new ArrayList<>();
        this.openAnimationProgress = 0.0F;
        this.lastToggleTime = 0L;
        int i = height;

        for (Module module : MinecraftInstance.XPowerClient.moduleManager.getModulesByCategory(category)) {
            this.renderers.add(new ModuleRenderer(module, this, i));
            i += height;
        }

        this.renderers.sort(Comparator.comparing(renderer -> renderer.getModule().getName()));
    }

    public void render(PoseStack stack) {
        this.updateAnimation();
        guiGraphics.fill(this.x, this.y, this.x + this.width, this.y + this.height, new Color(30, 30, 30, 200).getRGB());
        this.drawShadow(stack, this.x, this.y, this.width, this.height);
        guiGraphics.drawString(MinecraftInstance.mc.font,this.category.name(),(this.x + 8),(this.y + 8), Color.WHITE.getRGB(),true);
        if (this.extended || this.openAnimationProgress > 0.0F) {
            int i = this.height + this.scrollOffset;

            for (ModuleRenderer modulerenderer : this.renderers) {
                if (this.openAnimationProgress > 0.0F) {
                    int j = (int) ((float) modulerenderer.getHeight() * this.openAnimationProgress);
                    modulerenderer.render(stack, this.x, this.y + i, this.width, j);
                    i += j;
                }
            }
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (this.isHovered(mouseX, mouseY)) {
            if (mouseButton == 0) {
                this.dragging = true;
                this.dragX = (int) (mouseX - (double) this.x);
                this.dragY = (int) (mouseY - (double) this.y);
            } else if (mouseButton == 1) {
                this.extended = !this.extended;
                this.lastToggleTime = System.currentTimeMillis();
                this.updateButtons();
            }
        }

        if (this.extended) {
            for (ModuleRenderer modulerenderer : this.renderers) {
                modulerenderer.mouseClicked(mouseX, mouseY, mouseButton);
            }
        }
    }

    public void mouseReleased(int mouseButton) {
        if (mouseButton == 0 && this.dragging) {
            this.dragging = false;
        }

        if (this.extended) {
            for (ModuleRenderer modulerenderer : this.renderers) {
                modulerenderer.mouseReleased();
            }
        }
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (this.isHovered(mouseX, mouseY)) {
            this.scrollOffset = (int) ((double) this.scrollOffset + amount * 10.0);
            return true;
        } else {
            return false;
        }
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getWidth() {
        return this.width;
    }

    public void updatePosition(double mouseX, double mouseY) {
        if (this.dragging) {
            this.x = (int) (mouseX - (double) this.dragX);
            this.y = (int) (mouseY - (double) this.dragY);
        }
    }

    private boolean isHovered(double mouseX, double mouseY) {
        return mouseX > (double) this.x && mouseX < (double) (this.x + this.width) && mouseY > (double) this.y && mouseY < (double) (this.y + this.height);
    }

    public void updateButtons() {
        int i = this.height + this.scrollOffset;

        for (ModuleRenderer modulerenderer : this.renderers) {
            modulerenderer.updateOffset(i);
            i += modulerenderer.getHeight();
        }
    }

    public void onClose() {
        this.extended = false;
    }

    private void updateAnimation() {
        long i = System.currentTimeMillis();
        float f = this.extended ? 1.0F : 0.0F;
        if (this.openAnimationProgress != f) {
            float f1 = (float) (i - this.lastToggleTime) / 300.0F;
            this.openAnimationProgress = this.extended ? Math.min(1.0F, this.openAnimationProgress + f1) : Math.max(0.0F, this.openAnimationProgress - f1);
        }

        this.updateButtons();
    }

    private void drawShadow(PoseStack stack, int x, int y, int width, int height) {
        int i = new Color(0, 0, 0, 150).getRGB();
        guiGraphics.fill(x - 2, y - 2, x + width + 2, y, i);
        guiGraphics.fill(x - 2, y + height, x + width + 2, y + height + 2, i);
        guiGraphics.fill(x - 2, y, x, y + height, i);
        guiGraphics.fill(x + width, y, x + width + 2, y + height, i);
    }

    public List<ModuleRenderer> getRenderers() {
        return this.renderers;
    }
}
