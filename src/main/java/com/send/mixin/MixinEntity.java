package com.send.mixin;

import com.send.xpower.XPowerClient;
import com.send.xpower.events.RayTraceEvent;
import com.send.xpower.events.StrafeEvent;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
        value = {Entity.class},
        priority = 1
)
public abstract class MixinEntity {
    @Unique
    private static Vec3 openxpower$getInputVector(Vec3 pRelative, float pMotionScaler, float pFacing) {
        double d0 = pRelative.lengthSqr();
        if (d0 < 1.0E-7) {
            return Vec3.ZERO;
        } else {
            Vec3 vec3 = (d0 > 1.0 ? pRelative.normalize() : pRelative).scale((double) pMotionScaler);
            float f = Mth.sin(pFacing * (float) (Math.PI / 180.0));
            float f1 = Mth.cos(pFacing * (float) (Math.PI / 180.0));
            return new Vec3(vec3.x * (double) f1 - vec3.z * (double) f, vec3.y, vec3.z * (double) f1 + vec3.x * (double) f);
        }
    }
    @Shadow
    public abstract float getViewXRot(float var1);

    @Shadow
    public abstract float getViewYRot(float var1);

    @Shadow
    public abstract float getYRot();

    @Shadow
    public abstract Vec3 getDeltaMovement();

    @Shadow
    public abstract void setDeltaMovement(Vec3 var1);

    @Shadow
    protected abstract Vec3 calculateViewVector(float var1, float var2);


    @Shadow
    public abstract float getXRot();

    @Shadow
    public float yRotO;

    @Shadow
    public float xRotO;

    @ModifyArg(
            method = {"moveRelative"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;getInputVector(Lnet/minecraft/world/phys/Vec3;FF)Lnet/minecraft/world/phys/Vec3;",
                    ordinal = 0
            ),
            index = 2
    )
    private float modifyYaw(float yaw) {
        StrafeEvent strafe = new StrafeEvent(yaw);
        XPowerClient.Instance.eventManager.callEvent(strafe);
        return strafe.getYaw();
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    public final Vec3 getViewVector(float p_20253_) {
        float pitch = this.getViewXRot(p_20253_);
        float yaw = this.getViewYRot(p_20253_);
        Entity thisEntity = (Entity)(Object)this;
        if (thisEntity == Minecraft.getInstance().player) {
            RayTraceEvent lookEvent = new RayTraceEvent(thisEntity, yaw, pitch);
            XPowerClient.Instance.eventManager.callEvent(lookEvent);
            yaw = lookEvent.yaw;
            pitch = lookEvent.pitch;
        }

        return this.calculateViewVector(pitch, yaw);
    }
}
