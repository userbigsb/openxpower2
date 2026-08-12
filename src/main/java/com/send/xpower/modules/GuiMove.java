package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.BoolValue;
import net.minecraft.client.gui.screens.ChatScreen;

public class GuiMove extends Module {
    public final BoolValue noShift = new BoolValue("noShift", true);
    private final BoolValue noChatGui = new BoolValue("noChatGui", true);

    public GuiMove() {
        super("GuiMove", Category.Movement);
        this.addValue(this.noChatGui);
        this.addValue(this.noShift);
    }

    public boolean shouldHandleInputs() {
        return this.state && (!(mc.screen instanceof ChatScreen) || !this.noChatGui.get());
    }
}
