package com.send.xpower.events;

import com.send.xpower.events.event.Event;
import net.minecraft.network.protocol.Packet;

public class PositionItemEvent extends Event {
    private Packet<?> packet;

    public Packet<?> getPacket() {
        return this.packet;
    }

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }

    public PositionItemEvent(Packet<?> packet) {
        this.packet = packet;
    }
}
