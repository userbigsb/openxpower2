package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;

public class PacketDisabler extends Module {
    private final BoolValue AntiC02 = new BoolValue("AntiC02", false);
    private final BoolValue AntiC07 = new BoolValue("AntiC07", false);
    private final BoolValue AntiC03 = new BoolValue("AntiC03", false);
    private final BoolValue AntiC0F = new BoolValue("AntiC0F", false);
    private final BoolValue AntiC0E = new BoolValue("AntiC0E", false);

    public PacketDisabler() {
        super("PacketDisabler", Category.Client);
        this.addValue(this.AntiC02);
        this.addValue(this.AntiC03);
        this.addValue(this.AntiC07);
        this.addValue(this.AntiC0F);
        this.addValue(this.AntiC0E);
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (packet instanceof ServerboundMovePlayerPacket && this.AntiC03.get()) {
            event.setCancelled(true);
        }

        if (packet instanceof ServerboundPlayerActionPacket && this.AntiC07.get()) {
            event.setCancelled(true);
        }

        if (packet instanceof ServerboundPongPacket && this.AntiC0F.get()) {
            event.setCancelled(true);
        }

        if (packet instanceof ServerboundInteractPacket && this.AntiC02.get()) {
            event.setCancelled(true);
        }

        if (packet instanceof ServerboundContainerClickPacket && this.AntiC0E.get()) {
            event.setCancelled(true);
        }
    }
}
