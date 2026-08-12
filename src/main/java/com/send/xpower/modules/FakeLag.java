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

public class FakeLag extends Module {
    private final LinkedBlockingQueue<Packet<?>> packets = new LinkedBlockingQueue<>();
    private final BoolValue NoC0F = new BoolValue("NoC0F", true);
    private final BoolValue NodeLay = new BoolValue("NodeLay", true);
    private final IntValue maxPacketValue = new IntValue("MaxPacket", 15, 0, 50);
    private final BoolValue TickLowMove = new BoolValue("TickLowMove", true);
    private final IntValue Delay = new IntValue("Delay", 2, 0, 10);
    private final MSTimer pulseTimer = new MSTimer();
    private float delay = 0.0F;

    public FakeLag() {
        super("FakeLag", Category.Player);
        this.addValue(this.NoC0F);
        this.addValue(this.NodeLay);
        this.addValue(this.maxPacketValue);
        this.addValue(this.TickLowMove);
        this.addValue(this.Delay);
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
            while (!this.packets.isEmpty()) {
                PacketUtils.sendPacket(this.packets.poll());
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
            this.setState(false);
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        this.delay++;
    }

    @EventTarget
    private void onTick(TickEvent event) {
        if (this.NodeLay.get() && this.packets.size() >= this.maxPacketValue.get() && !this.packets.isEmpty()) {
            PacketUtils.sendPacket(this.packets.poll());
        }

        if (this.TickLowMove.get() && !this.packets.isEmpty() && this.delay >= (float) this.Delay.get()) {
            PacketUtils.sendPacket(this.packets.poll());
            this.delay--;
        }
    }

    @Override
    public String getTag() {
        return String.valueOf(this.packets.size());
    }

    @EventTarget
    private void onWorld(WorldEvent event) {
        this.setState(false);
    }
}
