package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.WorldEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.utils.MoveUtils;
import com.send.xpower.utils.OldNaming;
import com.send.xpower.utils.PacketUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;

import java.util.concurrent.LinkedBlockingQueue;

public class Stuck extends Module {
    private final BoolValue MoveFix = new BoolValue("MoveFix", true);
    private final BoolValue NoBadPacketsR = new BoolValue("NoBadPacketsR", true);
    private final BoolValue NoS32Send = new BoolValue("NoS32Send", false);
    private final BoolValue AutoSuperKB = new BoolValue("AutoSuperKB", false);
    private final LinkedBlockingQueue<Packet> inBus = new LinkedBlockingQueue<>();
    private double oldX = 0.0;
    private double oldY = 0.0;
    private double oldZ = 0.0;

    public Stuck() {
        super("Stuck", Category.Player, 71);
        this.addValue(this.NoBadPacketsR);
        this.addValue(this.MoveFix);
        this.addValue(this.NoS32Send);
        this.addValue(this.AutoSuperKB);
    }

    @Override
    public void onEnabled() {
        if (mc.player != null) {
            if (this.AutoSuperKB.get()) {
                XPowerClient.moduleManager.getModule(SuperKB.class).setState(true);
            }

            MoveUtils.stuckMove();
            this.oldX = mc.player.getX();
            this.oldY = mc.player.getY();
            this.oldZ = mc.player.getZ();
        }
    }

    @Override
    public void onDisabler() {
        if (mc.player != null) {
            if (this.AutoSuperKB.get()) {
                XPowerClient.moduleManager.getModule(SuperKB.class).setState(false);
            }

            mc.player.setPos(this.oldX, this.oldY, this.oldZ);
            if (this.MoveFix.get()) {
                MoveUtils.resMove();
            }

            this.inBus.forEach(packet -> packet.handle(mc.player.connection));
            this.inBus.clear();
        }
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (mc.player != null) {
            if (packet instanceof ServerboundMovePlayerPacket) {
                event.setCancelled(true);
            }

            if (packet instanceof ClientboundSetEntityMotionPacket) {
                event.setCancelled(true);
                this.inBus.add(packet);
            }

            if (packet instanceof ClientboundExplodePacket) {
                event.setCancelled(true);
                this.inBus.add(packet);
            }

            if (this.NoBadPacketsR.get() && packet instanceof ClientboundPingPacket) {
                event.setCancelled(true);
                if (!this.NoS32Send.get()) {
                    this.inBus.add(packet);
                }
            }

            if (packet instanceof ServerboundUseItemPacket || packet instanceof ServerboundUseItemOnPacket) {
                event.setCancelled(true);
                PacketUtils.sendPacket(OldNaming.C05PacketPlayerLook(mc.player.getYRot(), mc.player.getXRot(), mc.player.onGround()));
                PacketUtils.sendPacket(packet);
            }

            mc.execute(() -> {
                if (packet instanceof ClientboundPlayerPositionPacket) {
                    this.setState(false);
                }
            });
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        MoveUtils.stopMove();
    }

    @EventTarget
    private void onWorld(WorldEvent event) {
        this.setState(false);
    }
}
