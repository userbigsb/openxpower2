package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.render.clickGUI.magicseed.ClickGuiScreen;
import com.send.xpower.render.clickGUI.xpowerclient.NewClickGUI;

public class ClickGui extends Module {
    public static final BoolValue Background = new BoolValue("Background", true);
    private final ListValue StyleValue = new ListValue("Style", new String[]{"Normal", "New"}, "Normal");

    public ClickGui() {
        super("ClickGui", Category.Render, 344);
        this.addValue(this.StyleValue);
        this.addValue(Background);
    }

    @Override
    public void onEnabled() {
        String s = this.StyleValue.get();
        switch (s) {
            case "Normal":
                mc.setScreen(new ClickGuiScreen());
                break;
            case "New":
                mc.setScreen(new NewClickGUI());
        }

        this.setState(false);
    }
}
