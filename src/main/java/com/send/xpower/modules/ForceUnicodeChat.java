package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.utils.OldNaming;
import com.send.xpower.utils.PacketUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundChatPacket;

public class ForceUnicodeChat extends Module {
    public ForceUnicodeChat() {
        super("ForceUnicodeChat", Category.Misc);
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (!mc.isLocalServer()) {
            if (packet instanceof ServerboundChatPacket serverboundchatpacket && serverboundchatpacket.message().charAt(0) != '/') {
                PacketUtils.sendPacket(OldNaming.C01PacketChatMessage(this.buildUnicodeMessage(serverboundchatpacket.message())));
                event.setCancelled(true);
            }
        }
    }

    private String buildUnicodeMessage(String message) {
        if (message.charAt(0) != '@' && message.charAt(0) != '!') {
            StringBuilder stringbuilder = new StringBuilder();

            for (char c0 : message.toCharArray()) {
                if (c0 >= '!' && c0 <= 128) {
                    stringbuilder.append(Character.toChars(c0 + 'ﻠ'));
                } else {
                    stringbuilder.append(c0);
                }
            }

            return stringbuilder.toString();
        } else {
            return message;
        }
    }
}
