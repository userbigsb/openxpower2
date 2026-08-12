package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.IntValue;

public class CustomRGB extends Module {
    public static final IntValue StartRed = new IntValue("StartRed", 138, 0, 255);
    public static final IntValue StartGreen = new IntValue("StartGreen", 43, 0, 255);
    public static final IntValue StartBlue = new IntValue("StartBlue", 226, 0, 255);
    public static final IntValue StartAlpha = new IntValue("StartAlpha", 255, 0, 255);
    public static final IntValue StopRed = new IntValue("StopRed", 173, 0, 255);
    public static final IntValue StopGreen = new IntValue("StopGreen", 216, 0, 255);
    public static final IntValue StopBlue = new IntValue("StopBlue", 230, 0, 255);
    public static final IntValue StopAlpha = new IntValue("StopAlpha", 255, 0, 255);

    public CustomRGB() {
        super("CustomRGB", Category.Render);
        this.addValue(StartRed);
        this.addValue(StartGreen);
        this.addValue(StartBlue);
        this.addValue(StartAlpha);
        this.addValue(StopRed);
        this.addValue(StopGreen);
        this.addValue(StopBlue);
        this.addValue(StopAlpha);
    }

    @Override
    public void onEnabled() {
        this.setState(false);
    }
}
