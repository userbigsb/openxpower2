package com.send.xpower.utils;


import com.send.xpower.XPowerClient;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.RespawnEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGuiEvent.Post;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EventWrapper {
   @SubscribeEvent
   public void onRender(Post e) {
   }


   @EventTarget
   public void onMotion(MotionEvent e) {
      if (e.getType() == EventType.PRE && Minecraft.getInstance().player.tickCount <= 1) {
         XPowerClient.Instance.eventManager.callEvent(new RespawnEvent());
      }
   }
}
