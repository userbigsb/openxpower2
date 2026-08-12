package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.ListValue;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

public class NoFall extends Module {
    private final ListValue modeValue = new ListValue("Mode", new String[]{"NoGround", "SpoofGround"}, "NoGround");

    public NoFall() {
        super("NoFall", Category.Movement);
        this.addValue(this.modeValue);
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        String s = this.modeValue.get().toLowerCase();
        switch (s) {
            case "noground":
                if (packet instanceof ServerboundMovePlayerPacket serverboundmoveplayerpacket1) {
                    serverboundmoveplayerpacket1.onGround = false;
                }
                break;
            case "spoofground":
                if (packet instanceof ServerboundMovePlayerPacket serverboundmoveplayerpacket) {
                    serverboundmoveplayerpacket.onGround = true;
                }
        }
    }
}
