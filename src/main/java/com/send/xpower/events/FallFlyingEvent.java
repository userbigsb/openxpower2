package com.send.xpower.events;


import com.send.xpower.events.event.Event;

public class FallFlyingEvent extends Event {
   private float pitch;

   public void setPitch(float pitch) {
      this.pitch = pitch;
   }

   public float getPitch() {
      return this.pitch;
   }

   public FallFlyingEvent(float pitch) {
      this.pitch = pitch;
   }
}
