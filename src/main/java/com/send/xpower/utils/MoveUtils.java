package com.send.xpower.utils;

import com.send.xpower.events.MoveInputEvent;
import net.minecraft.world.entity.LivingEntity;

public class MoveUtils {
    private static double x = 0.0;
    private static double y = 0.0;
    private static double z = 0.0;

    public static void stuckMove() {
        if (MinecraftInstance.mc.player != null) {
            x = MinecraftInstance.mc.player.getDeltaMovement().x;
            y = MinecraftInstance.mc.player.getDeltaMovement().y;
            z = MinecraftInstance.mc.player.getDeltaMovement().z;
        }
    }

    public static void resMove() {
        if (MinecraftInstance.mc.player != null) {
            MinecraftInstance.mc.player.setDeltaMovement(x, y, z);
            x = 0.0;
            y = 0.0;
            z = 0.0;
        }
    }

    public static void stopMove() {
        if (MinecraftInstance.mc.player != null) {
            MinecraftInstance.mc.player.setDeltaMovement(0.0, 0.0, 0.0);
        }
    }

    public static void strafe(float speed) {
        if (MinecraftInstance.mc.player != null && isMoving()) {
            double d0 = getDirection();
            MinecraftInstance.mc.player.setDeltaMovement(-Math.sin(d0) * (double) speed, MinecraftInstance.mc.player.getDeltaMovement().y, Math.cos(d0) * (double) speed);
        }
    }

    public static float getSpeed(LivingEntity e) {
        double d0 = e.getX() - e.xOld;
        double d1 = e.getZ() - e.zOld;
        return (float) Math.sqrt(d0 * d0 + d1 * d1);
    }

    public static double getDirection() {
        float f = MinecraftInstance.mc.player.getYRot();
        if (MinecraftInstance.mc.player.input.forwardImpulse < 0.0F) {
            f += 180.0F;
        }

        float f1 = 1.0F;
        if (MinecraftInstance.mc.player.input.forwardImpulse < 0.0F) {
            f1 = -0.5F;
        } else if (MinecraftInstance.mc.player.input.forwardImpulse > 0.0F) {
            f1 = 0.5F;
        }

        if (MinecraftInstance.mc.player.input.leftImpulse > 0.0F) {
            f -= 90.0F * f1;
        }

        if (MinecraftInstance.mc.player.input.leftImpulse < 0.0F) {
            f += 90.0F * f1;
        }

        return Math.toRadians((double) f);
    }

    public static boolean isMoving() {
        return MinecraftInstance.mc.player != null
                && (MinecraftInstance.mc.player.input.forwardImpulse != 0.0F || MinecraftInstance.mc.player.input.leftImpulse != 0.0F);
    }

    private static float direction(float forward, float strafe) {
        float direction = MinecraftInstance.mc.player.getYRot();
        boolean isMovingForward = forward > 0.0F;
        boolean isMovingBack = forward < 0.0F;
        boolean isMovingRight = strafe > 0.0F;
        boolean isMovingLeft = strafe < 0.0F;
        boolean isMovingSideways = isMovingRight || isMovingLeft;
        boolean isMovingStraight = isMovingForward || isMovingBack;
        if (forward != 0.0F || strafe != 0.0F) {
            if (isMovingBack && !isMovingSideways) {
                return direction + 180.0F;
            }

            if (isMovingForward && isMovingLeft) {
                return direction + 45.0F;
            }

            if (isMovingForward && isMovingRight) {
                return direction - 45.0F;
            }

            if (!isMovingStraight && isMovingLeft) {
                return direction + 90.0F;
            }

            if (!isMovingStraight && isMovingRight) {
                return direction - 90.0F;
            }

            if (isMovingBack && isMovingLeft) {
                return direction + 135.0F;
            }

            if (isMovingBack) {
                return direction - 135.0F;
            }
        }

        return direction;
    }

    public static void fixMovement(MoveInputEvent event, float yaw) {
        float forward = event.getForward();
        float strafe = event.getStrafe();
        int angleUnit = 45;
        float angleTolerance = 22.5F;
        float directionFactor = Math.max(Math.abs(forward), Math.abs(strafe));
        double angleDifference = (double)MathHelper.wrapDegrees(direction(forward, strafe) - yaw);
        double angleDistance = Math.abs(angleDifference);
        forward = 0.0F;
        strafe = 0.0F;
        if (angleDistance <= (double)((float)angleUnit + angleTolerance)) {
            forward++;
        } else if (angleDistance >= (double)(180.0F - (float)angleUnit - angleTolerance)) {
            forward--;
        }

        if (angleDifference >= (double)((float)angleUnit - angleTolerance) && angleDifference <= (double)(180.0F - (float)angleUnit + angleTolerance)) {
            strafe--;
        } else if (angleDifference <= (double)((float)(-angleUnit) + angleTolerance) && angleDifference >= (double)(-180.0F + (float)angleUnit - angleTolerance)) {
            strafe++;
        }

        forward *= directionFactor;
        strafe *= directionFactor;
        event.setForward(forward);
        event.setStrafe(strafe);
    }

}
