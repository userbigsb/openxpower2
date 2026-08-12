package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.WorldEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.utils.MoveUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;

public class AntiKick extends Module {
    public final BoolValue kickchat = new BoolValue("KickChat", true);
    public final BoolValue kicknomove = new BoolValue("KickNoMove", true);
    public boolean kick = false;
    public String skickchat = null;

    public AntiKick() {
        super("AntiKick", Category.Misc);
        this.addValue(this.kickchat);
        this.addValue(this.kicknomove);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (this.kick && this.kicknomove.get()) {
            MoveUtils.stopMove();
        }
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (packet instanceof ClientboundPlayerPositionPacket && this.kick) {
            this.kick = false;
        }
    }

    @EventTarget
    private void onWorld(WorldEvent event) {
        this.kick = false;
        this.skickchat = null;
    }

    @Override
    public void onDisabler() {
        this.kick = false;
        this.skickchat = null;
    }

    public void setKick(boolean kick) {
        this.kick = kick;
    }

    public void setSkickchat(String skickchat) {
        this.skickchat = skickchat;
    }
}
