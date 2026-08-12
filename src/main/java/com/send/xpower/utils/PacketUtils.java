package com.send.xpower.utils;

import net.minecraft.network.protocol.Packet;

public class PacketUtils {
    public static boolean noPacket = false;

    public static void sendPacket(Packet<?> packet) {
        noPacket = true;
        MinecraftInstance.mc.player.connection.send(packet);
        noPacket = false;
    }
}
