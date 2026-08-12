package com.send.xpower.modules;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.WorldEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.MoveUtils;
import com.send.xpower.utils.timer.MSTimer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;

import java.util.concurrent.LinkedBlockingQueue;

public class Timer extends Module {
    public static float timerSpeed = 1.0F;
    public final FloatValue TimerSpeed = new FloatValue("TimerSpeed", 1.0F, 0.1F, 10.0F);
    private final BoolValue onMoveValue = new BoolValue("OnMove", true);
    private final BoolValue grimBypassDeBug = new BoolValue("GrimBypassDeBug", true);
    private final IntValue minBalance = new IntValue("MinBalance", 200, 0, 1000);
    private final FloatValue lowBalanceTimer = new FloatValue("LowBalanceTimer", 1.0F, 0.1F, 1.0F);
    private final BoolValue grimBypass = new BoolValue("GrimBypass", true);
    private final BoolValue Backtrack = new BoolValue("Backtrack", true);
    private final BoolValue NoS32Send = new BoolValue("NoS32Send", true);
    private final LinkedBlockingQueue<Packet> inBus = new LinkedBlockingQueue<>();
    private final MSTimer timer = new MSTimer();
    private float balance = 0.0F;

    public Timer() {
        super("Timer", Category.World);
        this.addValue(this.grimBypass);
        this.addValue(this.Backtrack);
        this.addValue(this.onMoveValue);
        this.addValue(this.grimBypassDeBug);
        this.addValue(this.TimerSpeed);
        this.addValue(this.minBalance);
        this.addValue(this.lowBalanceTimer);
        this.addValue(this.NoS32Send);
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (mc.player != null) {
            if (this.grimBypass.get()) {
                if (packet instanceof ClientboundPingPacket) {
                    event.setCancelled(true);
                    if (!this.NoS32Send.get()) {
                        this.inBus.add(packet);
                    }
                }

                if (this.Backtrack.get()) {
                    if (packet instanceof ClientboundMoveEntityPacket) {
                        event.setCancelled(true);
                        this.inBus.add(packet);
                    }

                    if (packet instanceof ClientboundTeleportEntityPacket) {
                        event.setCancelled(true);
                        this.inBus.add(packet);
                    }
                }

                if (packet instanceof ClientboundSetEntityMotionPacket) {
                    event.setCancelled(true);
                    this.inBus.add(packet);
                }

                if (packet instanceof ClientboundExplodePacket) {
                    event.setCancelled(true);
                    this.inBus.add(packet);
                }

                if (packet instanceof ClientboundSetEntityDataPacket) {
                    event.setCancelled(true);
                    this.inBus.add(packet);
                }

                if (packet instanceof ClientboundBlockUpdatePacket || packet instanceof ClientboundSectionBlocksUpdatePacket) {
                    event.setCancelled(true);
                    this.inBus.add(packet);
                }

                if (packet instanceof ServerboundMovePlayerPacket && (!event.isCancelled() || XPowerClient.moduleManager.getModule(Blink.class).getState())) {
                    this.balance -= 50.0F;
                    this.balance = this.balance + (float) this.timer.getElapsedTime();
                    this.timer.reset();
                }

                mc.execute(() -> {
                    if (packet instanceof ClientboundPlayerPositionPacket) {
                        this.setState(false);
                    }
                });
            }
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (this.grimBypass.get()) {
            if (this.onMoveValue.get()) {
                if (!(this.balance < (float) this.minBalance.get()) && MoveUtils.isMoving()) {
                    timerSpeed = this.TimerSpeed.get();
                } else {
                    timerSpeed = this.lowBalanceTimer.get();
                }
            } else if (this.balance < (float) this.minBalance.get()) {
                timerSpeed = this.lowBalanceTimer.get();
            } else {
                timerSpeed = this.TimerSpeed.get();
            }

            if (mc.player.tickCount % 20 == 0 && this.grimBypassDeBug.get()) {
                Chat.print("[" + "XPowerClient" + "] GrimTimer-Balance: " + this.balance);
            }
        } else {
            timerSpeed = this.TimerSpeed.get();
        }
    }

    private void reset() {
        this.balance = 0.0F;
        this.timer.reset();
    }

    @Override
    public void onDisabler() {
        this.inBus.forEach(packet -> packet.handle(mc.player.connection));
        this.inBus.clear();
        timerSpeed = 1.0F;
    }

    @Override
    public void onEnabled() {
        this.reset();
    }

    @Override
    public String getTag() {
        return "TimerSpeed: " + this.TimerSpeed.get();
    }

    @EventTarget
    private void onWorld(WorldEvent event) {
        this.reset();
        this.setState(false);
    }
}
