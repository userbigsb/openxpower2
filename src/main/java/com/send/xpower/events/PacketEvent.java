package com.send.xpower.events;

import com.send.xpower.events.event.Event;
import net.minecraft.network.protocol.Packet;

public class PacketEvent extends Event {
    private final Packet<?> packet;
    private boolean isCancelled = false;

    public PacketEvent(Packet<?> packet) {
        this.packet = packet;
    }

    public Packet<?> getPacket() {
        return this.packet;
    }

    public boolean isCancelled() {
        return this.isCancelled;
    }

    public void setCancelled(Boolean state) {
        this.isCancelled = state;
    }
}
