package com.send.xpower.api.file.configs;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.send.xpower.api.file.FileConfig;
import com.send.xpower.api.file.FileManager;
import com.send.xpower.api.module.Module;

import java.io.*;
import java.util.Map.Entry;

public class ModulesConfig extends FileConfig {
    public ModulesConfig(File file) {
        super(file);
    }

    @Override
    protected void loadConfig() throws IOException {
        JsonElement jsonelement = JsonParser.parseReader(new BufferedReader(new FileReader(this.getFile())));
        if (!(jsonelement instanceof JsonNull)) {
            JsonObject jsonobject = jsonelement.getAsJsonObject();

            for (Entry<String, JsonElement> entry : jsonobject.entrySet()) {
                JsonObject jsonobject1 = entry.getValue().getAsJsonObject();
                Module module = XPowerClient.moduleManager.getModuleByName(entry.getKey());
                if (module != null) {
                    module.fromJsonObject(jsonobject1);
                }
            }
        }
    }

    @Override
    protected void saveConfig() throws IOException {
        JsonObject jsonobject = new JsonObject();

        for (Module module : XPowerClient.moduleManager.moduleList()) {
            JsonObject jsonobject1 = module.toJsonObject();
            jsonobject.add(module.getName(), jsonobject1);
        }

        try (PrintWriter printwriter = new PrintWriter(new FileWriter(this.getFile(), false))) {
            printwriter.println(FileManager.PRETTY_GSON.toJson(jsonobject));
        }
    }
}
