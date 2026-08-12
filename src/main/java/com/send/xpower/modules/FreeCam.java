package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.utils.MoveUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPingPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.entity.player.Player;

import java.util.concurrent.LinkedBlockingQueue;

public class FreeCam extends Module {
    private final FloatValue speedValue = new FloatValue("Speed", 0.8F, 0.1F, 2.0F);
    private final BoolValue flyValue = new BoolValue("Fly", true);
    private final BoolValue noClipValue = new BoolValue("NoClip", true);
    private final BoolValue NoBadPacketsR = new BoolValue("NoBadPacketsR", true);
    private final BoolValue NoS32Send = new BoolValue("NoS32Send", true);
    private final LinkedBlockingQueue<Packet> inBus = new LinkedBlockingQueue<>();
    private double oldX = 0.0;
    private double oldY = 0.0;
    private double oldZ = 0.0;

    public FreeCam() {
        super("FreeCam", Category.Render);
        this.addValue(this.speedValue);
        this.addValue(this.flyValue);
        this.addValue(this.noClipValue);
        this.addValue(this.NoBadPacketsR);
        this.addValue(this.NoS32Send);
    }

    @Override
    public void onEnabled() {
        Player player = mc.player;
        if (player != null) {
            this.oldX = player.getX();
            this.oldY = player.getY();
            this.oldZ = player.getZ();
            if (this.noClipValue.get()) {
                player.noPhysics = true;
            }

            MoveUtils.stuckMove();
        }
    }

    @Override
    public void onDisabler() {
        Player player = mc.player;
        if (player != null) {
            player.setPos(this.oldX, this.oldY, this.oldZ);
            MoveUtils.resMove();
            this.inBus.forEach(packet -> packet.handle(mc.player.connection));
            this.inBus.clear();
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        Player player = mc.player;
        if (player != null) {
            if (this.noClipValue.get()) {
                player.noPhysics = true;
            }

            player.fallDistance = 0.0F;
            if (this.flyValue.get()) {
                float f = this.speedValue.get();
                player.setDeltaMovement(0.0, 0.0, 0.0);
                if (mc.options.keyJump.isDown()) {
                    player.setDeltaMovement(player.getDeltaMovement().add(0.0, (double) f, 0.0));
                }

                if (mc.options.keyShift.isDown()) {
                    player.setDeltaMovement(player.getDeltaMovement().add(0.0, (double) (-f), 0.0));
                }

                MoveUtils.strafe(f);
            }
        }
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (packet instanceof ServerboundMovePlayerPacket || packet instanceof ServerboundPlayerCommandPacket) {
            event.setCancelled(true);
        }

        mc.execute(() -> {
            if (packet instanceof ClientboundPlayerPositionPacket) {
                this.setState(false);
            }
        });
        if (this.NoBadPacketsR.get() && packet instanceof ClientboundPingPacket) {
            event.setCancelled(true);
            if (!this.NoS32Send.get()) {
                this.inBus.add(packet);
            }
        }
    }
}
