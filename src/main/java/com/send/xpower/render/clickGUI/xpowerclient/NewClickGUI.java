package com.send.xpower.render.clickGUI.xpowerclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.api.module.Category;
import com.send.xpower.modules.ClickGui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class NewClickGUI extends Screen {
    private final List<Frame> frames = new ArrayList<>();

    public NewClickGUI() {
        super(Component.nullToEmpty("Click GUI"));
        int i = 20;

        for (Category category : Category.values()) {
            this.frames.add(new Frame(i, 20, 120, 25, category));
            i += 140;
        }
    }

    public void render(@NotNull GuiGraphics poseStack, int mouseX, int mouseY, float partialTicks) {
        if (ClickGui.Background.get()) {
            this.renderBackground(poseStack);
        }

        for (Frame frame : this.frames) {
            frame.render(poseStack.pose());
            frame.updatePosition((double) mouseX, (double) mouseY);
        }

        super.render(poseStack, mouseX, mouseY, partialTicks);
    }

    public void onClose() {
        super.onClose();

        for (Frame frame : this.frames) {
            frame.onClose();
        }
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Frame frame : this.frames) {
            frame.mouseReleased(button);
        }

        return super.mouseReleased(mouseX, mouseY, button);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Frame frame : this.frames) {
            frame.mouseClicked(mouseX, mouseY, button);
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        boolean flag = false;

        for (Frame frame : this.frames) {
            if (frame.mouseScrolled(mouseX, mouseY, amount)) {
                flag = true;
            }
        }

        return flag || super.mouseScrolled(mouseX, mouseY, amount);
    }

    public boolean mouseDragged(double mouseX, double mouseY, int mouseButton, double deltaX, double deltaY) {
        for (Frame frame : this.frames) {
            for (ModuleRenderer modulerenderer : frame.getRenderers()) {
                if (modulerenderer.mouseDragged(mouseX, mouseY, mouseButton, deltaX, deltaY)) {
                    return true;
                }
            }
        }

        return super.mouseDragged(mouseX, mouseY, mouseButton, deltaX, deltaY);
    }
}
