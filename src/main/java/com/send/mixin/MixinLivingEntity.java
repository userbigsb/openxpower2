package com.send.mixin;

import com.send.xpower.XPowerClient;
import com.send.xpower.events.FallFlyingEvent;
import com.send.xpower.events.JumpEvent;
import com.send.xpower.events.RotationAnimationEvent;
import com.send.xpower.modules.NoJumpDelay;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {LivingEntity.class},
        priority = 1
)
public abstract class MixinLivingEntity {
    @Shadow
    private int noJumpDelay;

    @Inject(
            method = {"aiStep"},
            at = {@At("HEAD")}
    )
    private void nojumpdelay(CallbackInfo ci) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(NoJumpDelay.class).getState()) {
            this.noJumpDelay = 0;
        }
    }

    @Redirect(
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F",
                    opcode = 182,
                    ordinal = 0
            ),
            method = {"jumpFromGround"}
    )
    private float modifyJumpYaw(LivingEntity entity) {
        JumpEvent event = new JumpEvent(entity.getYRot());
        XPowerClient.Instance.eventManager.callEvent(event);
        return event.getYaw();
    }

    @Redirect(
            method = {"travel"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getXRot()F"
            )
    )
    private float hookModifyFallFlyingPitch(LivingEntity instance) {
        FallFlyingEvent event = new FallFlyingEvent(instance.getXRot());
        XPowerClient.Instance.eventManager.callEvent(event);
        return event.getPitch();
    }

    @Redirect(
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F"
            ),
            method = {"tickHeadTurn"}
    )
    private float modifyHeadYaw(LivingEntity entity) {
        if (entity == Minecraft.getInstance().player) {
            RotationAnimationEvent event = new RotationAnimationEvent(entity.getYRot(), 0.0F, 0.0F, 0.0F);
            XPowerClient.Instance.eventManager.callEvent(event);
            return event.getYaw();
        } else {
            return entity.getYRot();
        }
    }
}
