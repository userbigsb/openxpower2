package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.TickEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.WorldEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.PacketUtils;
import com.send.xpower.utils.timer.MSTimer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;

import java.util.concurrent.LinkedBlockingQueue;

public class Blink extends Module {
    private final LinkedBlockingQueue<Packet<?>> packets = new LinkedBlockingQueue<>();
    private final BoolValue NoC0F = new BoolValue("NoC0F", true);
    private final BoolValue pulseValue = new BoolValue("Pulse", false);
    private final IntValue pulseDelayValue = new IntValue("PulseDelay", 1000, 500, 5000);
    private final BoolValue nodeLay = new BoolValue("NodeLay", true);
    private final IntValue maxPacketValue = new IntValue("MaxPacket", 200, 50, 1000);
    private final BoolValue UpdateLowMove = new BoolValue("UpdateLowMove", true);
    private final IntValue BlinkDelay = new IntValue("BlinkDelay", 2, 0, 10);
    private final BoolValue HitSendPacket = new BoolValue("HitSendPacket", true);
    private final BoolValue S08NoPacket = new BoolValue("S08NoPacket", true);
    private final MSTimer pulseTimer = new MSTimer();
    private float delay = 0.0F;

    public Blink() {
        super("Blink", Category.Player);
        this.addValue(this.NoC0F);
        this.addValue(this.S08NoPacket);
        this.addValue(this.pulseValue);
        this.addValue(this.pulseDelayValue);
        this.addValue(this.nodeLay);
        this.addValue(this.maxPacketValue);
        this.addValue(this.HitSendPacket);
        this.addValue(this.UpdateLowMove);
        this.addValue(this.BlinkDelay);
    }

    @Override
    public void onEnabled() {
        if (mc.player != null) {
            this.pulseTimer.reset();
        }
    }

    @Override
    public void onDisabler() {
        if (mc.player != null) {
            if (XPowerClient.moduleManager.getModule(Stuck.class).getState()) {
                this.packets.clear();
            } else {
                this.blink();
            }
        }
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (packet instanceof ServerboundMovePlayerPacket) {
            event.setCancelled(true);
        }

        if (packet instanceof Pos
                || packet instanceof PosRot
                || packet instanceof ServerboundUseItemOnPacket
                || packet instanceof ServerboundUseItemPacket
                || packet instanceof ServerboundSwingPacket
                || packet instanceof ServerboundPlayerCommandPacket
                || packet instanceof ServerboundPlayerActionPacket
                || packet instanceof ServerboundInteractPacket
                || packet instanceof ServerboundSetCarriedItemPacket
                || packet instanceof ServerboundContainerClickPacket
                || packet instanceof ServerboundPongPacket && this.NoC0F.get()) {
            event.setCancelled(true);
            this.packets.add(packet);
        }

        if (packet instanceof ClientboundPlayerPositionPacket) {
            if (this.S08NoPacket.get()) {
                this.packets.clear();
            }

            this.setState(false);
        }
    }

    @EventTarget
    private void onTick(TickEvent event) {
        if (mc.player != null) {
            if (this.pulseValue.get() && this.pulseTimer.hasTimePassed((long) this.pulseDelayValue.get())) {
                this.blink();
                this.pulseTimer.reset();
            }

            if (this.nodeLay.get() && this.packets.size() >= this.maxPacketValue.get() && !this.packets.isEmpty()) {
                PacketUtils.sendPacket(this.packets.poll());
            }

            if (this.HitSendPacket.get() && mc.player.hurtTime > 8) {
                for (int i = 0; i < 10; i++) {
                    if (!this.packets.isEmpty()) {
                        PacketUtils.sendPacket(this.packets.poll());
                    }
                }
            }
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        this.delay++;
        if (this.UpdateLowMove.get() && !this.packets.isEmpty() && this.delay >= (float) this.BlinkDelay.get()) {
            PacketUtils.sendPacket(this.packets.poll());
            this.delay = 0.0F;
        }
    }

    @Override
    public String getTag() {
        return String.valueOf(this.packets.size());
    }

    private void blink() {
        while (!this.packets.isEmpty()) {
            PacketUtils.sendPacket(this.packets.poll());
        }
    }

    @EventTarget
    private void onWorld(WorldEvent event) {
        this.setState(false);
    }
}
