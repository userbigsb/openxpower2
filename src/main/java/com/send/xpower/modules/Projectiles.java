package com.send.xpower.modules;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.Render3DEvent;
import com.send.xpower.events.event.EventTarget;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class Projectiles extends Module {
    private final List<Vec3> path = new ArrayList<>();

    public Projectiles() {
        super("Projectiles", Category.Render);
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        Player player = mc.player;
        if (player != null && !player.getItemInHand(player.getUsedItemHand()).isEmpty()) {
            Item item = player.getItemInHand(player.getUsedItemHand()).getItem();
            boolean flag = false;
            float f = 1.5F;
            float f1 = 0.99F;
            float f2;
            if (item == Items.BOW) {
                if (!player.isUsingItem()) {
                    return;
                }

                flag = true;
                f2 = 0.05F;
                float f3 = (float) player.getTicksUsingItem() / 20.0F;
                f3 = (f3 * f3 + f3 * 2.0F) / 3.0F;
                if (f3 < 0.1F) {
                    return;
                }

                if (f3 > 1.0F) {
                    f3 = 1.0F;
                }

                f = f3 * 3.0F;
            } else if (item == Items.FISHING_ROD) {
                f2 = 0.04F;
                f1 = 0.92F;
            } else if (item == Items.SPLASH_POTION) {
                f2 = 0.05F;
                f = 0.5F;
            } else {
                if (item != Items.SNOWBALL && item != Items.ENDER_PEARL && item != Items.EGG) {
                    return;
                }

                f2 = 0.03F;
            }

            float f5 = player.getYRot();
            float f4 = player.getXRot();
            double d0 = player.getX() - Math.cos(Math.toRadians((double) f5)) * 0.16F;
            double d1 = player.getY() + (double) player.getEyeHeight() - 0.1F;
            double d2 = player.getZ() - Math.sin(Math.toRadians((double) f5)) * 0.16F;
            double d3 = -Math.sin(Math.toRadians((double) f5)) * Math.cos(Math.toRadians((double) f4)) * (flag ? 1.0 : 0.4);
            double d4 = -Math.sin(Math.toRadians((double) f4)) * (flag ? 1.0 : 0.4);
            double d5 = Math.cos(Math.toRadians((double) f5)) * Math.cos(Math.toRadians((double) f4)) * (flag ? 1.0 : 0.4);
            double d6 = Math.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
            d3 /= d6;
            d4 /= d6;
            d5 /= d6;
            d3 *= (double) f;
            d4 *= (double) f;
            d5 *= (double) f;
            this.path.clear();
            this.path.add(new Vec3(d0, d1, d2));

            for (boolean flag1 = false; !flag1 && d1 > 0.0; this.path.add(new Vec3(d0, d1, d2))) {
                d0 += d3;
                d1 += d4;
                d2 += d5;
                Vec3 vec3 = new Vec3(d0, d1, d2);
                Vec3 vec31 = new Vec3(d0 + d3, d1 + d4, d2 + d5);
                HitResult hitresult = mc.level.clip(new ClipContext(vec3, vec31, Block.COLLIDER, Fluid.NONE, player));
                if (hitresult.getType() != Type.MISS) {
                    flag1 = true;
                } else {
                    d4 -= (double) f2;
                    d3 *= (double) f1;
                    d5 *= (double) f1;
                }
            }

            if (!this.path.isEmpty()) {
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferbuilder = tesselator.getBuilder();
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                RenderSystem.lineWidth(2.0F);
                RenderSystem.setShaderColor(0.0F, 1.0F, 0.0F, 1.0F);
                bufferbuilder.begin(Mode.LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

                for (Vec3 vec32 : this.path) {
                    bufferbuilder.vertex(vec32.x, vec32.y, vec32.z).color(0, 1, 0, 1).endVertex();
                }

                tesselator.end();
                RenderSystem.disableBlend();
            }
        }
    }
}
