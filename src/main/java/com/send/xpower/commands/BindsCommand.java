package com.send.xpower.commands;

import com.send.xpower.api.command.Command;
import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Module;
import org.lwjgl.glfw.GLFW;

import java.util.Objects;

public class BindsCommand extends Command {
    public BindsCommand() {
        super("Review the key bindings", "binds", "keys");
    }

    @Override
    public void execute(String[] params) {
        Chat.print("Key Binds:");

        for (Module module : XPowerClient.moduleManager.moduleList()) {
            String s = module.getName();
            int i = module.getKey();
            if (i != 0) {
                String s1 = this.getKeyString(i);
                Chat.print(s + ": " + s1);
            }
        }
    }

    private String getKeyString(int keyBind) {
        String s = GLFW.glfwGetKeyName(keyBind, 0);
        return Objects.requireNonNullElse(s, "Unknown");
    }
}
