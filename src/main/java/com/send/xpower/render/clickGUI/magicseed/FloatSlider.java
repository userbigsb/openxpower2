package com.send.xpower.render.clickGUI.magicseed;

import com.send.xpower.events.value.FloatValue;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;

public class FloatSlider extends AbstractWidget {
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");
    private final FloatValue floatValue;
    private boolean isDragging;

    public FloatSlider(int x, int y, int width, int height, FloatValue floatValue) {
        super(x, y, width, height, Component.literal(floatValue.getName() + ": " + DECIMAL_FORMAT.format((double) floatValue.get())));
        this.floatValue = floatValue;
    }

    // 修改1: renderButton -> renderWidget, PoseStack -> GuiGraphics
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        float f = (this.floatValue.get() - this.floatValue.getMin()) / (this.floatValue.getMax() - this.floatValue.getMin());

        // 修改2: fill 不再需要 PoseStack
        guiGraphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, -11513776);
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

    public void onClick(double mouseX, double mouseY) {
        this.isDragging = true;
        this.updateSlider((float) mouseX);
    }

    public void onRelease(double mouseX, double mouseY) {
        this.isDragging = false;
    }

    public void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        if (this.isDragging) {
            this.updateSlider((float) mouseX);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput p_259858_) {

    }

    private void updateSlider(float mouseX) {
        // 修改4: this.x -> this.getX()
        float f = Mth.clamp((mouseX - (float) this.getX()) / (float) this.width, 0.0F, 1.0F);
        float f1 = this.floatValue.getMin() + (this.floatValue.getMax() - this.floatValue.getMin()) * f;
        this.floatValue.set(f1);
        // 修改5: TextComponent -> Component.literal
        this.setMessage(Component.literal(this.floatValue.getName() + ": " + DECIMAL_FORMAT.format((double) this.floatValue.get())));
    }

}