package com.send.xpower.api.command;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.commands.*;
import com.send.xpower.events.ChatEvent;
import com.send.xpower.events.event.EventInterface;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.utils.MinecraftInstance;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class CommandManager extends MinecraftInstance implements EventInterface {
    public final Map<String, Command> commands = new HashMap<>();

    public void registerCommands() {
        Chat.LOGGER.info("[CommandManager] Loading Commands...");
        this.registerCommand(
                BindCommand.class,
                BindsCommand.class,
                ConfigCommand.class,
                FriendCommand.class,
                HelpCommand.class,
                ReloadCommand.class,
                ToggleCommand.class,
                MusicCommand.class
        );
        XPowerClient.eventManager.register(this);
    }

    @SafeVarargs
    private void registerCommand(Class<? extends Command>... commandClasses) {
        for (Class<? extends Command> oclass : commandClasses) {
            try {
                Command command = oclass.getDeclaredConstructor().newInstance();

                for (String s : command.getNames()) {
                    this.commands.put(s.toLowerCase(), command);
                }
            } catch (Exception exception) {
                Chat.LOGGER.error("[CommandManager] Failed to load command: {} - {}", oclass.getSimpleName(), exception.getMessage());
                exception.printStackTrace();
            }
        }
    }

    @EventTarget
    private void onChat(ChatEvent event) {
        String s = event.getMessage();
        if (s.startsWith(".")) {
            event.setCancelled(true);
            String[] astring = s.substring(1).split(" ");
            String s1 = astring[0];
            Command command = this.commands.get(s1.toLowerCase());
            if (command != null) {
                command.execute(Arrays.copyOfRange(astring, 0, astring.length));
            } else {
                Chat.print("Error: " + s1 + " is not a command");
            }
        }
    }

    @Override
    public boolean handleEvents() {
        return true;
    }
}
