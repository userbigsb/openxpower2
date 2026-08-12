package com.send.xpower.events;


import com.send.xpower.events.event.Event;

public class AttackYawEvent extends Event {
   private float yaw;

   public float getYaw() {
      return this.yaw;
   }

   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   public AttackYawEvent(float yaw) {
      this.yaw = yaw;
   }
}
