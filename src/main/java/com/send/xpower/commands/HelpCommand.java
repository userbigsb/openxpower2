package com.send.xpower.commands;

import com.send.xpower.api.command.Command;
import com.send.xpower.api.lite.Chat;

import java.util.Map.Entry;

public class HelpCommand extends Command {
    public HelpCommand() {
        super("Provide instruction assistance", "help", "h");
    }

    @Override
    public void execute(String[] args) {
        Chat.print("Available commands:");

        for (Entry<String, Command> entry : XPowerClient.commandManager.commands.entrySet()) {
            String s = entry.getKey();
            Command command = entry.getValue();
            StringBuilder stringbuilder = new StringBuilder("." + s);

            for (String s1 : command.getNames()) {
                if (!s1.equals(s)) {
                    stringbuilder.append(", .").append(s1);
                }
            }

            stringbuilder.append(" - ").append(command.getDescription());
            Chat.print(stringbuilder.toString());
        }
    }
}
