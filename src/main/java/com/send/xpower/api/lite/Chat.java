package com.send.xpower.api.lite;

import com.send.xpower.modules.Animations;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.*;

public class Chat {
    public static final Logger LOGGER = LogManager.getLogger("XPowerClient");

    public static void print(String message) {
        if (!MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).NoLogAndChat.get()) {
            if (MinecraftInstance.mc.player != null && MinecraftInstance.mc.gui != null) {
                MinecraftInstance.mc.gui.getChat().addMessage(Component.literal(ChatFormatting.YELLOW + message));
            } else {
                LOGGER.info(message);
            }
        }
    }
}
