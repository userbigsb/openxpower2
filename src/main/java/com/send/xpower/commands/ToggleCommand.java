package com.send.xpower.commands;

import com.send.xpower.api.command.Command;
import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Module;

public class ToggleCommand extends Command {
    public ToggleCommand() {
        super("Switch function", "t", "toggle");
    }

    @Override
    public void execute(String[] args) {
        if (args.length > 1) {
            String s = args[1];
            Module module = XPowerClient.moduleManager.getModuleByName(s);
            if (module != null) {
                module.toggle();
                Chat.print("Toggled module: " + s);
            } else {
                Chat.print("Module not found: " + s);
            }
        } else {
            Chat.print("Usage: .toggle <moduleName>");
        }
    }
}
