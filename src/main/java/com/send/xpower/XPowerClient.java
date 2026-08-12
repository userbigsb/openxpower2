package com.send.xpower;

import com.send.xpower.api.command.CommandManager;
import com.send.xpower.api.file.FileManager;
import com.send.xpower.api.module.ModuleManager;
import com.send.xpower.events.ShutdownEvent;
import com.send.xpower.events.event.EventManager;
import com.send.xpower.utils.player.rotation.RotationManager;
import com.send.xpower.utils.sound.SoundManager;
import net.minecraftforge.fml.common.Mod;

@Mod("xpowerclient")
public class XPowerClient {
    public static XPowerClient Instance;
    public final String CLIENTNAME = "XPowerClient";
    public final String CLIENTVERSION = "3.0";
    public EventManager eventManager;
    public ModuleManager moduleManager;
    public CommandManager commandManager;
    public FileManager fileManager;
    public SoundManager soundManager;
    public RotationManager rotationManager;
    public boolean isStarting;

    public XPowerClient() {
        Instance = this;
    }

    public void LoadClient() {
        this.isStarting = true;
        this.eventManager = new EventManager();
        this.eventManager.registerEvent();
        this.moduleManager = new ModuleManager();
        this.rotationManager = new RotationManager();
        this.fileManager = new FileManager();
        this.commandManager = new CommandManager();
        this.soundManager = new SoundManager();
        this.moduleManager.registerModules();
        this.commandManager.registerCommands();
        this.fileManager.loadConfig(this.fileManager.modulesConfig);
        this.soundManager.loadSounds();
        this.isStarting = false;
        this.eventManager.register(new RotationManager());
    }

    public void onStop() {
        this.eventManager.callEvent(new ShutdownEvent());
        this.fileManager.saveConfig(this.fileManager.modulesConfig);
    }
}
