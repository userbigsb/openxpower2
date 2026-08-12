package com.send.xpower.modules;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.ListValue;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;

import java.util.Arrays;

public class ClientSpoof extends Module {
    private final ListValue modeValue = new ListValue("Mode", new String[]{"NoPacket", "Heypixel", "DeBug"}, "NoPacket");

    public ClientSpoof() {
        super("ClientSpoof", Category.Client);
        this.addValue(this.modeValue);
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        String s = this.modeValue.get().toLowerCase();
        switch (s) {
            case "nopacket":
                if (packet instanceof ServerboundCustomPayloadPacket) {
                    event.setCancelled(true);
                }
                break;
            case "heypixel":
                if (packet instanceof ServerboundCustomPayloadPacket) {
                    event.setCancelled(true);
                }
                break;
            case "debug":
                if (packet instanceof ServerboundCustomPayloadPacket serverboundcustompayloadpacket) {
                    Chat.print(
                            "Send Packet ServerboundCustomPayloadPacket(identifier: "
                                    + serverboundcustompayloadpacket.getIdentifier()
                                    + ", data: "
                                    + Arrays.toString(new byte[serverboundcustompayloadpacket.getData().readableBytes()])
                                    + ")"
                    );
                }

                if (packet instanceof ClientboundCustomPayloadPacket clientboundcustompayloadpacket) {
                    Chat.print(
                            "Received Packet ClientboundCustomPayloadPacket(identifier: "
                                    + clientboundcustompayloadpacket.getIdentifier()
                                    + ", data: "
                                    + Arrays.toString(new byte[clientboundcustompayloadpacket.getData().readableBytes()])
                                    + ")"
                    );
                }
        }
    }
}
