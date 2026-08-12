package com.send.xpower.commands;

import com.send.xpower.api.command.Command;
import com.send.xpower.api.lite.Chat;

public class ReloadCommand extends Command {
    public ReloadCommand() {
        super("Overloaded configurations", "reload", "rl");
    }

    @Override
    public void execute(String[] args) {
        XPowerClient.isStarting = true;
        XPowerClient.fileManager.loadConfig(XPowerClient.fileManager.modulesConfig);
        Chat.print("The profile is overloaded");
        XPowerClient.isStarting = false;
    }
}
