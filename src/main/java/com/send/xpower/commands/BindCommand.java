package com.send.xpower.commands;

import com.send.xpower.api.command.Command;
import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Module;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

public class BindCommand extends Command {
    private final Map<String, Integer> bindMap = new HashMap<>();

    public BindCommand() {
        super("Modify the BindKey", "bind", "key");
        this.bindMap.put("none", 0);
        this.bindMap.put("rshift", 344);
        this.bindMap.put("lshift", 340);
        this.bindMap.put("rctrl", 345);
        this.bindMap.put("lctrl", 341);
        this.bindMap.put("ralt", 346);
        this.bindMap.put("lalt", 342);

        for (Field field : GLFW.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getName().startsWith("GLFW_KEY_")) {
                field.setAccessible(true);

                try {
                    String s = field.getName().substring(9).toLowerCase();
                    this.bindMap.put(s, (Integer) field.get(null));
                } catch (IllegalAccessException illegalaccessexception) {
                }
            }
        }
    }

    @Override
    public void execute(String[] params) {
        if (params.length >= 3) {
            String s = params[1].trim().toLowerCase();
            String s1 = params[2].trim().toLowerCase();
            Module module = XPowerClient.moduleManager.getModuleByName(s);
            if (module != null) {
                Integer integer = this.bindMap.get(s1);
                if (integer != null) {
                    module.setKeyBind(integer);
                    Chat.print("Bind Module " + module.getName() + " to " + s1);
                } else {
                    module.setKeyBind(0);
                    Chat.print("Bind Module " + module.getName() + " to None");
                }
            } else {
                Chat.print("Error: " + s + " not found.");
            }
        } else {
            Chat.print("Usage: .bind <module> <key>");
        }
    }
}
