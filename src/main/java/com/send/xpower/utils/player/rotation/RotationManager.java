package com.send.xpower.utils.player.rotation;

import com.send.xpower.XPowerClient;
import com.send.xpower.events.*;
import com.send.xpower.events.event.EventInterface;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import com.send.xpower.modules.BedBreaker;
import com.send.xpower.modules.Killaura;
import com.send.xpower.modules.Scaffold;
import com.send.xpower.utils.MoveUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RotationManager implements EventInterface {
   private static final Logger log = LogManager.getLogger(RotationManager.class);
   private static final Minecraft mc = Minecraft.getInstance();
   public static Vector2f rotations;
   public static Vector2f lastRotations;
   public static Vector2f animationRotation;
   public static Vector2f lastAnimationRotation;
   public static boolean active = false;

   public static void setRotations(Vector2f rotations) {
      RotationManager.rotations = rotations;
   }

   @EventTarget
   public void onRespawn(RespawnEvent e) {
      lastRotations = null;
      rotations = null;
   }

   @EventTarget()
   public void updateGlobalYaw(RunTicksEvent e) {
      if (e.getType() == EventType.PRE && mc.player != null) {
         Killaura aura = XPowerClient.Instance.moduleManager.getModule(Killaura.class);
         Scaffold scaffold = XPowerClient.Instance.moduleManager.getModule(Scaffold.class);
         BedBreaker bedBreaker = XPowerClient.Instance.moduleManager.getModule(BedBreaker.class);
         active = true;

         if (aura.getState() && Killaura.rotation != null) {
            setRotations(Killaura.rotation);
         }else if(scaffold.getState() && scaffold.rotation != null && scaffold.SilentRotation.get()) {
            setRotations(scaffold.rotation);
         }else if (bedBreaker.getState() && bedBreaker.rotationsValue.get() && !bedBreaker.throughWallsValue.get().equals("Heypixel") && bedBreaker.vecrotation != null) {
            setRotations(bedBreaker.vecrotation);
         }else{
            active = false;
         }
      }
   }

   @EventTarget
   public void onAnimation(RotationAnimationEvent e) {
      if (animationRotation != null && lastAnimationRotation != null) {
         e.setYaw(animationRotation.x);
         e.setLastYaw(lastAnimationRotation.x);
         e.setPitch(animationRotation.y);
         e.setLastPitch(lastAnimationRotation.y);
      }
   }

   @EventTarget
   public void onPre(MotionEvent e) {
      if (e.getType() == EventType.PRE) {
         if (rotations == null || lastRotations == null) {
            rotations = lastRotations = new Vector2f(mc.player.getYRot(), mc.player.getXRot());
         }

         lastAnimationRotation = animationRotation;
         float yaw = rotations.x;
         float pitch = rotations.y;
         if (!Float.isNaN(yaw) && !Float.isNaN(pitch) && active) {
            e.setYaw(yaw);
            e.setPitch(pitch);
         }

         animationRotation = new Vector2f(e.getYaw(), e.getPitch());

         lastRotations = new Vector2f(e.getYaw(), e.getPitch());
      }
   }

   @EventTarget
   public void onMove(MoveInputEvent event) {
      if (active && rotations != null) {
         float yaw = rotations.x;
         MoveUtils.fixMovement(event, yaw);
      }
   }

   @EventTarget
   public void onMove(RayTraceEvent event) {
      if (rotations != null && event.entity == mc.player && active) {
         event.setYaw(rotations.x);
         event.setPitch(rotations.y);
      }
   }

   @EventTarget
   public void onItemRayTrace(UseItemRayTraceEvent event) {
      if (rotations != null && active) {
         event.setYaw(rotations.x);
         event.setPitch(rotations.y);
      }
   }

   @EventTarget
   public void onStrafe(StrafeEvent event) {
      if (active && rotations != null) {
         event.setYaw(rotations.x);
      }
   }

   @EventTarget
   public void onJump(JumpEvent event) {
      if (active && rotations != null) {
         event.setYaw(rotations.x);
      }
   }

   @EventTarget()
   public void onPositionItem(PositionItemEvent e) {
      if (active && rotations != null) {
         PosRot packet = (PosRot)e.getPacket();
         PosRot newPacket = new PosRot(packet.getX(0.0), packet.getY(0.0), packet.getZ(0.0), rotations.getX(), rotations.getY(), packet.isOnGround());
         e.setPacket(newPacket);
      }
   }

   @EventTarget
   public void onFallFlying(FallFlyingEvent e) {
      if (rotations != null) {
         e.setPitch(rotations.y);
      }
   }

   @EventTarget
   public void onAttack(AttackYawEvent e) {
      if (rotations != null) {
         e.setYaw(rotations.x);
      }
   }

   @Override
   public boolean handleEvents() {
      return true;
   }
}
