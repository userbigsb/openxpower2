package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.event.EventTarget;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;

public class Rotations extends Module {
    public Rotations() {
        super("Rotations", Category.Render);
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (mc.player != null) {
            if (packet instanceof ServerboundMovePlayerPacket serverboundmoveplayerpacket
                    && (serverboundmoveplayerpacket instanceof PosRot || serverboundmoveplayerpacket instanceof Rot)) {
                float f = serverboundmoveplayerpacket.yRot;
                mc.player.setYBodyRot(f);
                mc.player.setYHeadRot(f);
            }
        }
    }
}
