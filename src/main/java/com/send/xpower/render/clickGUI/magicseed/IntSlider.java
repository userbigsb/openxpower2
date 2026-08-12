package com.send.xpower.render.clickGUI.magicseed;

import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

public class IntSlider extends AbstractWidget {
    private final IntValue intValue;
    private boolean isDragging;

    public IntSlider(int x, int y, int width, int height, IntValue intValue) {
        super(x, y, width, height, Component.literal(intValue.getName() + ": " + intValue.get()));
        this.intValue = intValue;
    }

    // 修改1: 方法名 renderButton -> renderWidget，参数 PoseStack -> GuiGraphics
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        float f = (float) (this.intValue.get() - this.intValue.getMin()) / (float) (this.intValue.getMax() - this.intValue.getMin());

        // 修改2: fill 不再需要 PoseStack 参数
        guiGraphics.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), -11513776);
        guiGraphics.fill(this.getX(), this.getY(), this.getX() + (int) ((float) this.width * f), this.getY() + this.height, -5592406);

        // 修改3: drawCenteredString 改用 guiGraphics
        guiGraphics.drawCenteredString(
                MinecraftInstance.mc.font,
                this.getMessage(),
                this.getX() + this.width / 2,
                this.getY() + (this.height - 8) / 2,
                -1
        );
    }

    // 修改4: 鼠标点击时用 updateSlider 更新值
    public void onClick(double mouseX, double mouseY) {
        this.isDragging = true;
        this.updateSlider(mouseX);
    }

    public void onRelease(double mouseX, double mouseY) {
        this.isDragging = false;
    }

    public void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        if (this.isDragging) {
            this.updateSlider(mouseX);
        }
    }

    private void updateSlider(double mouseX) {
        float f = Mth.clamp((float) (mouseX - (double) this.getX()) / (float) this.width, 0.0F, 1.0F);
        int i = this.intValue.getMin() + Math.round((float) (this.intValue.getMax() - this.intValue.getMin()) * f);
        this.intValue.set(i);
        this.setMessage(Component.literal(this.intValue.getName() + ": " + this.intValue.get()));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput p_259858_) {

    }
}