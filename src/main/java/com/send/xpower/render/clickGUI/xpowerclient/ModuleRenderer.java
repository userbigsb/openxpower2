package com.send.xpower.render.clickGUI.xpowerclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModuleRenderer {
    private static final int COMPONENT_HEIGHT = 25;
    private final Module module;
    private final Frame parent;
    private final List<Object> values;
    private final Map<ListValue, Boolean> listValueExpandedStates = new HashMap<>();
    private int offset;
    private boolean extended;
    private float openProgress;
    private long lastToggleTime;
    private boolean dragging = false;
    private Object draggingValue = null;
    private GuiGraphics guiGraphics = new GuiGraphics(Minecraft.getInstance(),MinecraftInstance.mc.renderBuffers().bufferSource());

    public ModuleRenderer(Module module, Frame parent, int offset) {
        this.module = module;
        this.parent = parent;
        this.offset = offset;
        this.extended = false;
        this.openProgress = 0.0F;
        this.lastToggleTime = 0L;
        this.values = new ArrayList<>(module.getValues());
    }

    public void render(PoseStack stack, int x, int y, int width, int height) {
        this.updateAnimation();
        guiGraphics.fill(x, y, x + width, y + height, new Color(40, 40, 40, 180).getRGB());
        Font font = MinecraftInstance.mc.font;
        String s = this.module.getName();
        int i = this.module.getState() ? Color.GREEN.getRGB() : Color.WHITE.getRGB();
        stack.pushPose();
        guiGraphics.drawString(MinecraftInstance.mc.font, s, (x + 8), (y + 8), i);
        stack.popPose();
        if (this.extended || this.openProgress > 0.0F) {
            int j = y + 25;

            for (Object object : this.values) {
                int k = (int) (25.0F * this.openProgress);
                if (object instanceof BoolValue boolvalue) {
                    this.renderBoolValue(stack, boolvalue, x + 8, j);
                } else if (object instanceof FloatValue floatvalue) {
                    this.renderFloatValue(stack, floatvalue, x + 8, j, width - 16);
                } else if (object instanceof IntValue intvalue) {
                    this.renderIntValue(stack, intvalue, x + 8, j, width - 16);
                } else if (object instanceof ListValue listvalue) {
                    this.renderListValue(stack, listvalue, x + 8, j, width - 16);
                    if (this.isListValueExpanded(listvalue)) {
                        j += listvalue.getValues().length * 25;
                    }
                }

                j += k;
            }
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (this.isHovered(mouseX, mouseY, this.parent.getX(), this.parent.getY() + this.offset, this.parent.getWidth())) {
            if (mouseButton == 0) {
                this.module.toggle();
            } else if (mouseButton == 1) {
                this.extended = !this.extended;
                this.lastToggleTime = System.currentTimeMillis();
                this.parent.updateButtons();
            }
        }

        if (this.extended) {
            int i = this.parent.getY() + this.offset + 25;

            for (Object object : this.values) {
                if (object instanceof BoolValue boolvalue) {
                    if (this.isHovered(mouseX, mouseY, this.parent.getX(), i, this.parent.getWidth())) {
                        boolvalue.set(!boolvalue.get());
                    }
                } else if (object instanceof ListValue listvalue) {
                    if (this.isHovered(mouseX, mouseY, this.parent.getX(), i, this.parent.getWidth())) {
                        this.listValueExpandedStates.put(listvalue, !this.isListValueExpanded(listvalue));
                    } else if (this.isListValueExpanded(listvalue)) {
                        int j = i + 25;

                        for (String s : listvalue.getValues()) {
                            if (this.isHovered(mouseX, mouseY, this.parent.getX(), j, this.parent.getWidth())) {
                                listvalue.set(s);
                                this.listValueExpandedStates.put(listvalue, false);
                                break;
                            }

                            j += 25;
                        }
                    }
                } else if ((object instanceof FloatValue || object instanceof IntValue)
                        && this.isHovered(mouseX, mouseY, this.parent.getX(), i, this.parent.getWidth())) {
                    this.dragging = true;
                    this.draggingValue = object;
                }

                i += 25;
                if (object instanceof ListValue && this.isListValueExpanded((ListValue) object)) {
                    i += 25 * ((ListValue) object).getValues().length;
                }
            }
        }
    }

    public void mouseReleased() {
        this.dragging = false;
        this.draggingValue = null;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int mouseButton, double deltaX, double deltaY) {
        if (this.dragging && this.draggingValue != null) {
            if (this.draggingValue instanceof FloatValue floatvalue) {
                this.adjustFloatValue(floatvalue, mouseX, this.parent.getX(), this.parent.getWidth());
            } else if (this.draggingValue instanceof IntValue intvalue) {
                this.adjustIntValue(intvalue, mouseX, this.parent.getX(), this.parent.getWidth());
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean isListValueExpanded(ListValue listValue) {
        return this.listValueExpandedStates.getOrDefault(listValue, false);
    }

    private boolean isHovered(double mouseX, double mouseY, int x, int y, int width) {
        return mouseX > (double) x && mouseX < (double) (x + width) && mouseY > (double) y && mouseY < (double) (y + 25);
    }

    public int getHeight() {
        int i = 25;
        if (this.extended) {
            for (Object object : this.values) {
                i += 25;
                if (object instanceof ListValue) {
                    ListValue listvalue = (ListValue) object;
                    if (this.isListValueExpanded(listvalue)) {
                        i += 25 * listvalue.getValues().length;
                    }
                }
            }
        }

        return i;
    }

    private void updateAnimation() {
        long i = System.currentTimeMillis();
        float f = this.extended ? 1.0F : 0.0F;
        if (this.openProgress != f) {
            float f1 = (float) (i - this.lastToggleTime) / 300.0F;
            this.openProgress = this.extended ? Math.min(1.0F, this.openProgress + f1) : Math.max(0.0F, this.openProgress - f1);
        }

        this.parent.updateButtons();
    }

    private void renderBoolValue(PoseStack stack, BoolValue boolValue, int x, int y) {
        Font font = MinecraftInstance.mc.font;
        String s = boolValue.getName() + ": " + (boolValue.get() ? "ON" : "OFF");
        int i = boolValue.get() ? Color.GREEN.getRGB() : Color.RED.getRGB();
        guiGraphics.drawString(MinecraftInstance.mc.font, s,  x, y + 8, i);
    }

    private void renderFloatValue(PoseStack stack, FloatValue floatValue, int x, int y, int width) {
        Font font = MinecraftInstance.mc.font;
        String s = floatValue.getName() + ": " + String.format("%.2f", floatValue.get());
        guiGraphics.drawString(MinecraftInstance.mc.font, s, x,(y + 5), Color.WHITE.getRGB());
        int i = (int) ((floatValue.get() - floatValue.getMin()) / (floatValue.getMax() - floatValue.getMin()) * (float) width);
        guiGraphics.fill( x, y + 15, x + width, y + 17, new Color(70, 70, 70).getRGB());
        guiGraphics.fill( x + i - 2, y + 13, x + i + 2, y + 19, Color.WHITE.getRGB());
    }

    private void renderIntValue(PoseStack stack, IntValue intValue, int x, int y, int width) {
        Font font = MinecraftInstance.mc.font;
        String s = intValue.getName() + ": " + intValue.get();
        guiGraphics.drawString(MinecraftInstance.mc.font, s,  x,  (y + 5), Color.WHITE.getRGB());
        int i = (int) ((float) (intValue.get() - intValue.getMin()) / (float) (intValue.getMax() - intValue.getMin()) * (float) width);
        guiGraphics.fill( x, y + 15, x + width, y + 17, new Color(70, 70, 70).getRGB());
        guiGraphics.fill( x + i - 2, y + 13, x + i + 2, y + 19, Color.WHITE.getRGB());
    }

    private void renderListValue(PoseStack stack, ListValue listValue, int x, int y, int width) {
        Font font = MinecraftInstance.mc.font;
        String s = listValue.getName() + ": " + listValue.get();
        guiGraphics.drawString(MinecraftInstance.mc.font, s,x, (y + 5), Color.WHITE.getRGB());
        if (this.isListValueExpanded(listValue)) {
            int i = y + 25;

            for (String s1 : listValue.getValues()) {
                String s2 = listValue.getName() + ": " + s1;
                guiGraphics.drawString(MinecraftInstance.mc.font, s2,  x,  (i + 5), Color.WHITE.getRGB());
                i += 25;
            }
        }
    }

    private void adjustFloatValue(FloatValue floatValue, double mouseX, int sliderX, int sliderWidth) {
        float f = floatValue.getMin();
        float f1 = floatValue.getMax();
        float f2 = (float) (mouseX - (double) sliderX) / (float) sliderWidth;
        float f3 = Math.max(f, Math.min(f1, f2 * (f1 - f) + f));
        floatValue.set(f3);
    }

    private void adjustIntValue(IntValue intValue, double mouseX, int sliderX, int sliderWidth) {
        float f = (float) intValue.getMin();
        float f1 = (float) intValue.getMax();
        float f2 = (float) (mouseX - (double) sliderX) / (float) sliderWidth;
        int i = Math.round(Math.max(f, Math.min(f1, f2 * (f1 - f) + f)));
        intValue.set(i);
    }

    public void updateOffset(int offset) {
        this.offset = offset;
    }

    public Module getModule() {
        return this.module;
    }
}
