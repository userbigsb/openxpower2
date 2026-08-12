package com.send.xpower.api.file;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.send.xpower.api.file.configs.ModulesConfig;
import com.send.xpower.api.lite.Chat;
import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.file.FileUtils;

import java.io.File;

public class FileManager extends MinecraftInstance {
    public static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();
    public final File baseDir = new File(FileUtils.getAppDataDir(), "XPowerClient");
    public final File dir = new File(this.baseDir, "Bjd");
    public final ModulesConfig modulesConfig = new ModulesConfig(new File(this.dir, "modules.json"));
    public final File soundsDir = new File(this.dir, "sounds");
    public final File configDir = new File(this.dir, "configs");
    public final File fontDir = new File(this.dir, "fonts");
    public boolean firstStart = false;

    public FileManager() {
        if (!this.baseDir.exists()) {
            this.baseDir.mkdirs();
        }

        if (!this.dir.exists()) {
            this.dir.mkdir();
            this.firstStart = true;
        }

        if (!this.soundsDir.exists()) {
            this.soundsDir.mkdir();
        }

        if (!this.configDir.exists()) {
            this.configDir.mkdir();
        }

        if (!this.fontDir.exists()) {
            this.fontDir.mkdir();
        }
    }

    public void loadConfigs(FileConfig... configs) {
        for (FileConfig fileconfig : configs) {
            this.loadConfig(fileconfig);
        }
    }

    public void loadConfig(FileConfig config) {
        if (!config.hasConfig()) {
            Chat.LOGGER.info("[FileManager] Skipped loading config: {}.", config.getFile().getName());
            this.saveConfig(config, true);
        } else {
            try {
                config.loadConfig();
                Chat.LOGGER.info("[FileManager] Loaded config: {}.", config.getFile().getName());
            } catch (Throwable throwable) {
                Chat.LOGGER.error("[FileManager] Failed to load config file: {}.", config.getFile().getName(), throwable);
            }
        }
    }

    public void saveConfig(FileConfig config) {
        this.saveConfig(config, false);
    }

    private void saveConfig(FileConfig config, boolean ignoreStarting) {
        if (ignoreStarting || !XPowerClient.isStarting) {
            try {
                if (!config.hasConfig()) {
                    config.createConfig();
                }

                config.saveConfig();
                Chat.LOGGER.info("[FileManager] Saved config: {}.", config.getFile().getName());
            } catch (Throwable throwable) {
                Chat.LOGGER.error("[FileManager] Failed to save config file: {}.", config.getFile().getName(), throwable);
            }
        }
    }
}
