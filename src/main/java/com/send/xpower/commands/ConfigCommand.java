package com.send.xpower.commands;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.send.xpower.api.command.Command;
import com.send.xpower.api.file.FileManager;
import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Module;
import com.send.xpower.modules.ClientSetting;

import java.io.*;
import java.util.Map.Entry;

public class ConfigCommand extends Command {
    public ConfigCommand() {
        super("Modify the configuration", "config", "cfg");
    }

    @Override
    public void execute(String[] args) {
        if (args.length <= 1) {
            Chat.print("Usage: .config <load/save/list>");
        } else {
            File file1 = XPowerClient.fileManager.configDir;
            String s = args[1].toLowerCase();

            try {
                switch (s) {
                    case "load":
                        if (args.length == 2) {
                            Chat.print("Usage: .config load <name>");
                            return;
                        }

                        String s2 = this.ensureJsonSuffix(args[2]);
                        File file4 = new File(file1, s2);
                        if (!file4.exists()) {
                            Chat.print("Configuration file not found: " + args[2]);
                            return;
                        }

                        XPowerClient.isStarting = true;

                        try {
                            try (FileReader filereader = new FileReader(file4)) {
                                JsonObject jsonobject2 = JsonParser.parseReader(filereader).getAsJsonObject();

                                for (Entry<String, JsonElement> entry : jsonobject2.entrySet()) {
                                    Module module1 = XPowerClient.moduleManager.getModuleByName(entry.getKey());
                                    if (module1 != null) {
                                        JsonObject jsonobject = entry.getValue().getAsJsonObject();
                                        module1.fromJsonObject(jsonobject);
                                    }
                                }

                                Chat.print("Configuration loaded successfully: " + file4.getName());
                            } catch (IOException ioexception1) {
                                Chat.print("Failed to load configuration: " + file4.getName());
                            }
                            break;
                        } finally {
                            XPowerClient.isStarting = false;
                        }
                    case "save":
                        if (args.length == 2) {
                            Chat.print("Usage: .config save <name>");
                            return;
                        }

                        String s1 = this.ensureJsonSuffix(args[2]);
                        File file3 = new File(file1, s1);

                        try (PrintWriter printwriter = new PrintWriter(new FileWriter(file3, false))) {
                            JsonObject jsonobject1 = new JsonObject();

                            for (Module module : XPowerClient.moduleManager.moduleList()) {
                                jsonobject1.add(module.getName(), module.toJsonObject());
                            }

                            printwriter.println(FileManager.PRETTY_GSON.toJson(jsonobject1));
                            Chat.print("Configuration saved successfully: " + file3.getName());
                        } catch (IOException ioexception) {
                            Chat.print("Failed to save configuration: " + file3.getName());
                        }

                        if (XPowerClient.moduleManager.getModule(ClientSetting.class).SaveConfigOpenFile.get()) {
                            try {
                                String s3 = System.getProperty("os.name").toLowerCase();
                                Runtime runtime = Runtime.getRuntime();
                                if (s3.contains("win")) {
                                    runtime.exec("explorer " + file1.getAbsolutePath());
                                } else if (s3.contains("mac")) {
                                    runtime.exec("open " + file1.getAbsolutePath());
                                } else if (!s3.contains("nix") && !s3.contains("nux") && !s3.contains("aix")) {
                                    Chat.print("不支持的操作系统: " + s3);
                                } else {
                                    runtime.exec("xdg-open " + file1.getAbsolutePath());
                                }
                            } catch (Exception exception) {
                                Chat.print("Failed to open the save directory: " + file1.getAbsolutePath());
                            }
                        }
                        break;
                    case "list":
                        Chat.print("Available configurations:");
                        File[] afile = file1.listFiles((d, name) -> name.endsWith(".json"));
                        if (afile != null && afile.length > 0) {
                            for (File file2 : afile) {
                                Chat.print("- " + file2.getName());
                            }
                        } else {
                            Chat.print("No configuration files found.");
                        }
                        break;
                    default:
                        Chat.print("Usage: .config <load/save/list>");
                }
            } catch (Exception exception1) {
                Chat.print("An error occurred: " + exception1.getMessage());
            }
        }
    }

    private String ensureJsonSuffix(String fileName) {
        return fileName.endsWith(".json") ? fileName : fileName + ".json";
    }
}
