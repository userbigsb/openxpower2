package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;

public class Animations extends Module {
    public final ListValue BlockMods = new ListValue("BlockMods", new String[]{"None", "1.8", "1.7", "push"}, "1.8");
    public final BoolValue noBlockDestroyParticles = new BoolValue("NoBlockDestroyParticles", true);
    public final BoolValue NoParticles = new BoolValue("NoParticles", true);
    public final BoolValue BlockOnlySword = new BoolValue("BlockOnlySword", true);
    public final BoolValue NoBob = new BoolValue("NoBob", true);
    public final BoolValue NoFov = new BoolValue("NoFov", true);
    public final IntValue Fov = new IntValue("Fov", 90, 30, 165);
    public final BoolValue NoHurtCam = new BoolValue("NoHurtCam", true);
    public final BoolValue PlayerSize = new BoolValue("PlayerSize", false);
    public final FloatValue PlayerSizeValue = new FloatValue("PlayerSize", 0.5F, 0.01F, 5.0F);
    public final BoolValue PlayerSizeAllplayer = new BoolValue("PlayerSizeAllplayer", true);
    public final BoolValue NoLogAndChat = new BoolValue("NoLogAndChat", false);
    public final BoolValue CameraNoClip = new BoolValue("CameraNoClip", true);
    public final BoolValue Chams = new BoolValue("Chams", true);
    public final ListValue GuiAnimation = new ListValue("GuiAnimation", new String[]{"None", "Zoom", "VSlide", "HSlide", "HVSlide"}, "None");
    public final BoolValue KillauraAutoBlock = new BoolValue("KillauraAutoBlock", true);

    public Animations() {
        super("Animations", Category.Render);
        this.addValue(this.BlockMods);
        this.addValue(this.BlockOnlySword);
        this.addValue(this.NoLogAndChat);
        this.addValue(this.CameraNoClip);
        this.addValue(this.GuiAnimation);
        this.addValue(this.noBlockDestroyParticles);
        this.addValue(this.NoParticles);
        this.addValue(this.NoBob);
        this.addValue(this.NoFov);
        this.addValue(this.Fov);
        this.addValue(this.NoHurtCam);
        this.addValue(this.PlayerSize);
        this.addValue(this.PlayerSizeValue);
        this.addValue(this.PlayerSizeAllplayer);
        this.addValue(this.Chams);
        this.addValue(this.KillauraAutoBlock);
    }

    @Override
    public void onEnabled() {
        this.setState(false);
    }
}
