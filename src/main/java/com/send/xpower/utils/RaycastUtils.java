package com.send.xpower.utils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public class RaycastUtils {
    public static boolean isWallBetween(Entity target) {
        if (target == null) {
            return true;
        } else {
            for (double d0 = 0.1; d0 < 0.9; d0 += 0.1) {
                Vec3 vec3 = MinecraftInstance.mc.player.getEyePosition();
                Vec3 vec31 = target.position().add(0.0, (double) target.getBbHeight() * d0, 0.0);
                BlockHitResult blockhitresult = MinecraftInstance.mc
                        .level
                        .clip(new ClipContext(vec3, vec31, Block.COLLIDER, Fluid.NONE, MinecraftInstance.mc.player));

                // 修改: getBlockPos().getCenter().closerThan()
                if (blockhitresult.getType() == Type.MISS ||
                        blockhitresult.getBlockPos().getCenter().closerThan(vec31, 0.1)) {
                    return false;
                }
            }
            return true;
        }
    }
}