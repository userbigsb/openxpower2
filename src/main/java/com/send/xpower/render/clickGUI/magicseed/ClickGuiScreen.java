package com.send.xpower.render.clickGUI.magicseed;

import com.send.xpower.api.module.Module;
import com.send.xpower.modules.ClickGui;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ClickGuiScreen extends Screen {
    private static final int MODULE_BUTTON_WIDTH = 120;
    private static final int MODULE_BUTTON_HEIGHT = 20;
    private static final int CATEGORY_LABEL_HEIGHT = 15;
    private static final int SPACING = 10;
    private static final int SCROLL_SPEED = 15;
    private final Map<String, List<Module>> modulesByCategory;
    private int scrollOffset = 0;

    public ClickGuiScreen() {
        super(Component.literal("ClickGui"));
        this.modulesByCategory = MinecraftInstance.XPowerClient
                .moduleManager
                .moduleList()
                .stream()
                .collect(Collectors.groupingBy(Module::getCategory, TreeMap::new, Collectors.toList()));
    }

    // 修改1: render 方法参数改为 GuiGraphics
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        if (ClickGui.Background.get()) {
            this.renderBackground(guiGraphics);
        }

        int i = 10 - this.scrollOffset;

        for (Entry<String, List<Module>> entry : this.modulesByCategory.entrySet()) {
            i = this.renderCategoryLabel(guiGraphics, entry.getKey(), i);
            i = this.renderModuleButtons(guiGraphics, entry.getValue(), i, mouseX, mouseY);
        }

        super.render(guiGraphics, mouseX, mouseY, delta);
    }

    // 修改2: 参数改为 GuiGraphics
    private int renderCategoryLabel(GuiGraphics guiGraphics, String category, int yOffset) {
        guiGraphics.drawCenteredString(this.font, category, this.width / 2, yOffset, -1);
        return yOffset + 15 + 10;
    }

    // 修改3: 参数改为 GuiGraphics
    private int renderModuleButtons(GuiGraphics guiGraphics, List<Module> modules, int yOffset, int mouseX, int mouseY) {
        int i = this.calculateColumnCount();
        modules.sort((m1, m2) -> m1.getName().compareToIgnoreCase(m2.getName()));

        for (int j = 0; j < modules.size(); j++) {
            Module module = modules.get(j);
            int k = j % i;
            int l = j / i;
            int i1 = this.calculateButtonX(k);
            int j1 = yOffset + l * 30;
            this.renderModuleButton(guiGraphics, module, i1, j1, mouseX, mouseY);
        }

        return yOffset + this.calculateYOffset(modules.size(), i);
    }

    private int calculateColumnCount() {
        return (this.width - 20) / 130;
    }

    private int calculateButtonX(int column) {
        return 10 + column * 130;
    }

    private int calculateYOffset(int moduleCount, int columnCount) {
        return ((moduleCount - 1) / columnCount + 1) * 30;
    }

    // 修改4: 参数改为 GuiGraphics，用 guiGraphics.fill 和 guiGraphics.drawString
    private void renderModuleButton(GuiGraphics guiGraphics, Module module, int x, int y, int mouseX, int mouseY) {
        boolean flag = mouseX >= x && mouseX < x + 120 && mouseY >= y && mouseY < y + 20;
        int i = module.getState() ? -2130706433 : -2139062144;
        int j = module.getState() ? -1 : -8355712;

        // fill 不再需要 PoseStack
        guiGraphics.fill(x, y, x + 120, y + 20, flag ? -2130706433 : i);
        // drawString 改用 guiGraphics.drawString
        guiGraphics.drawString(
                this.font,
                module.getName(),
                x + 5,
                y + (20 - 9) / 2,
                j,
                false  // 不需要阴影
        );
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int i = 10 - this.scrollOffset;

        for (Entry<String, List<Module>> entry : this.modulesByCategory.entrySet()) {
            i += 25;
            int j = this.calculateColumnCount();
            int k = i;

            for (int l = 0; l < entry.getValue().size(); l++) {
                Module module = entry.getValue().get(l);
                int i1 = l % j;
                int j1 = l / j;
                int k1 = this.calculateButtonX(i1);
                int l1 = k + j1 * 30;
                if (this.isMouseOverButton(mouseX, mouseY, k1, l1)) {
                    this.handleModuleClick(button, module);
                    return true;
                }
            }

            i = k + this.calculateYOffset(entry.getValue().size(), j);
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isMouseOverButton(double mouseX, double mouseY, int buttonX, int buttonY) {
        return mouseX >= (double) buttonX && mouseX < (double) (buttonX + 120) && mouseY >= (double) buttonY && mouseY < (double) (buttonY + 20);
    }

    private void handleModuleClick(int button, Module module) {
        if (button == 0) {
            module.toggle();
        } else if (button == 1) {
            this.minecraft.setScreen(new ModuleConfigScreen(this, module));
        }
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        this.scrollOffset = (int) ((double) this.scrollOffset - delta * 15.0);
        return true;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.onClose();
            return true;
        } else {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    public void onClose() {
        this.minecraft.setScreen(null);
    }
}