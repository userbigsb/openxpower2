package com.send.xpower.events;

import com.send.xpower.events.event.Event;
import com.send.xpower.events.event.EventType;

public class RunTicksEvent extends Event {
   private final EventType type;

   public EventType getType() {
      return this.type;
   }

   public RunTicksEvent(EventType type) {
      this.type = type;
   }
}