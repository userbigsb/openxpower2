package com.send.xpower.events;

import com.send.xpower.events.event.Event;

public class ChatEvent extends Event {
    private final String message;
    private boolean isCancelled = false;

    public ChatEvent(String message) {
        this.message = message;
    }

    public String getMessage() {
        return this.message;
    }

    public boolean isCancelled() {
        return this.isCancelled;
    }

    public void setCancelled(Boolean state) {
        this.isCancelled = state;
    }
}
