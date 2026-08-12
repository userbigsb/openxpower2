package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.TickEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.ListValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class EntitySpeed extends Module {
    private final ListValue modeValue = new ListValue("Mode", new String[]{"Pre", "Post", "Motion", "Update", "Tick"}, "Pre");
    private final BoolValue NoMove = new BoolValue("NoMove", true);
    private final BoolValue TargetStrafe = new BoolValue("TargetStrafe", true);
    private final BoolValue TargetStrafeOnlyKillaura = new BoolValue("TargetStrafeOnlyKillaura", true);
    private final BoolValue NoGroundTargetStrafe = new BoolValue("NoGroundTargetStrafe", false);
    private final FloatValue MinSpeed = new FloatValue("MinSpeed", 0.3F, 0.0F, 1.0F);
    private final FloatValue SpeedXZ = new FloatValue("SpeedXZ", 0.3F, 0.0F, 1.0F);
    private final FloatValue SpeedY = new FloatValue("SpeedY", 0.6F, 0.0F, 1.0F);
    private final FloatValue Boost = new FloatValue("Boost", 0.05F, 0.01F, 0.1F);

    public EntitySpeed() {
        super("EntitySpeed", Category.Movement, 76);
        this.addValue(this.modeValue);
        this.addValue(this.NoMove);
        this.addValue(this.TargetStrafe);
        this.addValue(this.TargetStrafeOnlyKillaura);
        this.addValue(this.NoGroundTargetStrafe);
        this.addValue(this.MinSpeed);
        this.addValue(this.SpeedXZ);
        this.addValue(this.SpeedY);
        this.addValue(this.Boost);
    }

    @EventTarget
    private void onMotion(MotionEvent event) {
        String s = this.modeValue.get().toLowerCase();
        switch (s) {
            case "pre":
                if (event.getType() == EventType.PRE) {
                    this.runSpeed();
                }
                break;
            case "post":
                if (event.getType() == EventType.POST) {
                    this.runSpeed();
                }
                break;
            case "motion":
                this.runSpeed();
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (this.modeValue.get().equalsIgnoreCase("update")) {
            this.runSpeed();
        }
    }

    @EventTarget
    private void onTick(TickEvent event) {
        if (this.modeValue.get().equalsIgnoreCase("tick")) {
            this.runSpeed();
        }
    }

    private void runSpeed() {
        if (!XPowerClient.moduleManager.getModule(Timer.class).getState()
                && !XPowerClient.moduleManager.getModule(Blink.class).getState()
                && mc.player != null
                && mc.level != null
                && !mc.player.isSpectator()) {
            if (mc.player.input.forwardImpulse != 0.0F || mc.player.input.leftImpulse != 0.0F || !this.NoMove.get()) {
                int i = 0;
                AABB aabb = mc.player.getBoundingBox().inflate((double) this.SpeedXZ.get(), (double) this.SpeedY.get(), (double) this.SpeedXZ.get());
                List<LivingEntity> list = mc.level.getEntitiesOfClass(LivingEntity.class, aabb);
                LivingEntity livingentity = null;
                double d0 = Double.MAX_VALUE;

                for (LivingEntity livingentity1 : list) {
                    if (livingentity1.getId() != mc.player.getId() && !(livingentity1 instanceof ArmorStand)) {
                        i++;
                        double d1 = (double) mc.player.distanceTo(livingentity1);
                        if (d1 < d0) {
                            d0 = d1;
                            livingentity = livingentity1;
                        }
                    }
                }

                double d2;
                if (!this.TargetStrafe.get() || livingentity == null) {
                    d2 = Math.toRadians((double) this.getMoveYaw(mc.player));
                } else if (mc.player.onGround() && this.NoGroundTargetStrafe.get()) {
                    d2 = Math.toRadians((double) this.getMoveYaw(mc.player));
                } else if (this.TargetStrafeOnlyKillaura.get() && XPowerClient.moduleManager.getModule(Killaura.class).AllTarget == null) {
                    d2 = Math.toRadians((double) this.getMoveYaw(mc.player));
                } else {
                    d2 = Math.toRadians((double) this.getTargetStrafeYaw(mc.player, livingentity));
                }

                double d3 = (double) (this.Boost.get() * (float) i);
                Vec3 vec3 = new Vec3(-Math.sin(d2) * d3, 0.0, Math.cos(d2) * d3);
                mc.player.setDeltaMovement(mc.player.getDeltaMovement().add(vec3));
            }
        }
    }

    private float getMoveYaw(LocalPlayer player) {
        float f = player.getYRot();
        if (player.input.forwardImpulse != 0.0F && player.input.leftImpulse == 0.0F) {
            f += player.input.forwardImpulse > 0.0F ? 0.0F : 180.0F;
        } else if (player.input.forwardImpulse != 0.0F) {
            if (player.input.forwardImpulse > 0.0F) {
                f += player.input.leftImpulse > 0.0F ? -45.0F : 45.0F;
            } else {
                f -= player.input.leftImpulse > 0.0F ? -45.0F : 45.0F;
            }

            f += player.input.forwardImpulse > 0.0F ? 0.0F : 180.0F;
        } else if (player.input.leftImpulse != 0.0F) {
            f += player.input.leftImpulse > 0.0F ? -90.0F : 90.0F;
        }

        return f;
    }

    private float getTargetStrafeYaw(LocalPlayer player, LivingEntity target) {
        double d0 = target.getX() - player.getX();
        double d1 = target.getZ() - player.getZ();
        return d0 * d0 + d1 * d1 < (double) (this.MinSpeed.get() * this.MinSpeed.get())
                ? (float) (Math.toDegrees(Math.atan2(d1, d0) + (Math.PI / 2)) - 90.0)
                : (float) (Math.atan2(d1, d0) * (180.0 / Math.PI) - 90.0);
    }
}
