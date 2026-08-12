package com.send.xpower.modules;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.WorldEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.timer.MSTimer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;

public class LagChecker extends Module {
    private final BoolValue lagChat = new BoolValue("LagChat", true);
    private final BoolValue noti = new BoolValue("Noti", true);
    private final BoolValue lagClear = new BoolValue("lagclear", true);
    private final FloatValue lagThreshold = new FloatValue("Lag", 1000.0F, 0.0F, 10000.0F);
    private final FloatValue notiDelay = new FloatValue("NotiDelay", 1000.0F, 0.0F, 10000.0F);
    private final IntValue notiTimer = new IntValue("NotiTimer", 250, 0, 2500);
    private final MSTimer timer = new MSTimer();
    private int lag = 0;

    public LagChecker() {
        super("LagChecker", Category.Misc);
        this.addValue(this.lagChat);
        this.addValue(this.noti);
        this.addValue(this.lagClear);
        this.addValue(this.lagThreshold);
        this.addValue(this.notiDelay);
        this.addValue(this.notiTimer);
    }

    @Override
    public void onDisabler() {
        this.lag = 0;
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (packet instanceof ClientboundPlayerPositionPacket) {
            this.lag++;
            if (this.noti.get() && this.timer.hasTimePassed((long) this.notiDelay.get()) && this.lag > 0) {
                HUD.addNotification("LagChecker", "Lag！(Lag: " + this.lag + " 次)", HUD.NotifyType.WARNING, this.notiTimer.get());
                Chat.print("[" + "XPowerClient" + "] Lag!");
                this.timer.reset();
            }

            if ((float) this.lag >= this.lagThreshold.get()) {
                if (this.lagChat.get()) {
                    mc.player.sendSystemMessage( Component.literal("/hub"));
                }

                Chat.print("Lag " + this.lagThreshold.get() + " AutoClear!");
                this.lag = 0;
            }
        }
    }

    @EventTarget
    private void onWorld(WorldEvent event) {
        if (this.lagClear.get()) {
            this.lag = 0;
        }
    }

    @Override
    public String getTag() {
        return "Lag " + this.lag;
    }
}
