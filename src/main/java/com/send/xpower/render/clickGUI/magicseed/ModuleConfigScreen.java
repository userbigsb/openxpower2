package com.send.xpower.render.clickGUI.magicseed;

import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.modules.ClickGui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.Arrays;
import java.util.Map;

public class ModuleConfigScreen extends Screen {
    private static final int PADDING = 10;
    private static final int BUTTON_WIDTH = 120;
    private static final int BUTTON_HEIGHT = 25;
    private static final Map<Integer, String> KEY_NAMES = Map.ofEntries(
            Map.entry(32, "SPACE"),
            Map.entry(44, ","),
            Map.entry(45, "-"),
            Map.entry(46, "."),
            Map.entry(47, "/"),
            Map.entry(59, ";"),
            Map.entry(61, "="),
            Map.entry(91, "["),
            Map.entry(92, "\\"),
            Map.entry(93, "]"),
            Map.entry(96, "`"),
            Map.entry(256, "ESC"),
            Map.entry(257, "ENTER"),
            Map.entry(258, "TAB"),
            Map.entry(259, "BACKSPACE"),
            Map.entry(260, "INSERT"),
            Map.entry(261, "DELETE"),
            Map.entry(262, "RIGHT"),
            Map.entry(263, "LEFT"),
            Map.entry(264, "DOWN"),
            Map.entry(265, "UP"),
            Map.entry(266, "PAGE UP"),
            Map.entry(267, "PAGE DOWN"),
            Map.entry(268, "HOME"),
            Map.entry(269, "END"),
            Map.entry(340, "LEFT SHIFT"),
            Map.entry(341, "LEFT CTRL"),
            Map.entry(342, "LEFT ALT"),
            Map.entry(344, "RIGHT SHIFT"),
            Map.entry(345, "RIGHT CTRL"),
            Map.entry(346, "RIGHT ALT"),
            Map.entry(347, "MENU")
    );
    private final Screen parent;
    private final Module module;
    private boolean bindingKey;
    private Button bindButton;
    private int scrollOffset;
    private int maxYOffset;

    public ModuleConfigScreen(Screen parent, Module module) {
        super(Component.literal("Module Config"));
        this.parent = parent;
        this.module = module;
        this.bindingKey = false;
        this.scrollOffset = 0;
        this.maxYOffset = 0;
    }

    protected void init() {
        super.init();
        int i = 10;
        int j = this.height / 4 + 10;

        // 修改1: bindButton 改用 Button.builder()
        this.bindButton = Button.builder(
                        Component.literal("Bind Key"),
                        (Button button) -> this.bindingKey = true
                )
                .bounds(i, j, 120, 25)
                .build();
        this.addRenderableWidget(this.bindButton);
        j += 35;

        for (Object object : this.module.getValues()) {
            if (object instanceof BoolValue boolvalue) {
                // 修改2: BoolValue 按钮改用 Button.builder()
                Button button = Button.builder(
                                Component.literal(boolvalue.getName() + ": " + boolvalue.get()),
                                (Button btn) -> {
                                    boolvalue.set(!boolvalue.get());
                                    btn.setMessage(Component.literal(boolvalue.getName() + ": " + boolvalue.get()));
                                }
                        )
                        .bounds(i, j, 120, 25)
                        .build();
                this.addRenderableWidget(button);
            } else if (object instanceof FloatValue floatvalue) {
                FloatSlider floatslider = new FloatSlider(i, j, 120, 25, floatvalue);
                this.addRenderableWidget(floatslider);
            } else if (object instanceof IntValue intvalue) {
                IntSlider intslider = new IntSlider(i, j, 120, 25, intvalue);
                this.addRenderableWidget(intslider);
            } else if (object instanceof ListValue listvalue) {
                // 修改3: CycleButton 改用 Component.literal
                CycleButton<String> cyclebutton = CycleButton.<String>builder((String value) -> {
                            return Component.literal(value);
                        })
                        .withValues(Arrays.asList(listvalue.getValues()))
                        .withInitialValue(listvalue.get())
                        .create(i, j, 120, 25,
                                Component.literal(listvalue.getName() + ": " + listvalue.get()),
                                (CycleButton<String> button, String selected) -> {
                                    listvalue.set(selected);
                                    button.setMessage(Component.literal(listvalue.getName() + ": " + selected));
                                }
                        );
                this.addRenderableWidget(cyclebutton);
            }

            i += 130;
            if (i + 120 + 10 > this.width) {
                i = 10;
                j += 35;
            }
        }

        this.maxYOffset = j + 25 + 10 - this.height / 4;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        this.scrollOffset = Math.max(0, Math.min(this.maxYOffset, this.scrollOffset - (int) (delta * 10.0)));
        return true;
    }

    // 修改4: render 方法参数改为 GuiGraphics
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        if (ClickGui.Background.get()) {
            this.renderBackground(guiGraphics);
        }

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0, -this.scrollOffset, 0.0);

        // 修改5: drawCenteredString 改用 guiGraphics.drawCenteredString
        guiGraphics.drawCenteredString(
                this.font,
                this.module.getName() + " Config",
                this.width / 2,
                10,
                -1
        );

        String s = "Keybind: " + (this.bindingKey ? "Press a key..." : this.getKeyName(this.module.getKey()));
        guiGraphics.drawCenteredString(
                this.font,
                s,
                this.width / 2,
                this.height / 4 - 30,
                -1
        );

        super.render(guiGraphics, mouseX, mouseY, delta);
        guiGraphics.pose().popPose();
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.bindingKey && keyCode != 256) {
            this.module.setKeyBind(keyCode);
            this.bindingKey = false;
            this.bindButton.setMessage(Component.literal("Bind Key"));
            return true;
        } else if (keyCode == 256) {
            if (this.bindingKey) {
                this.module.setKeyBind(0);
            }
            this.minecraft.setScreen(this.parent);
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    private String getKeyName(int keyCode) {
        return KEY_NAMES.getOrDefault(keyCode, "Unknown");
    }
}