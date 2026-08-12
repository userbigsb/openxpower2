package com.send.mixin;

import com.send.xpower.XPowerClient;
import com.send.xpower.events.AttackYawEvent;
import com.send.xpower.modules.KeepSprint;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
        value = {Player.class},
        priority = 1
)
public class MixinPlayer {
    @Redirect(
            method = {"attack"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"
            )
    )
    private void hookSlowVelocity(Player instance, Vec3 velocity) {
        if (!MinecraftInstance.XPowerClient.moduleManager.getModule(KeepSprint.class).getState()) {
            instance.setDeltaMovement(velocity);
        }
    }

    @Redirect(
            method = {"attack"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;getYRot()F"
            )
    )
    private float hookFixRotation(Player instance) {
        AttackYawEvent event = new AttackYawEvent(instance.getYRot());
        XPowerClient.Instance.eventManager.callEvent(event);
        return event.getYaw();
    }

    @Redirect(
            method = {"attack"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;setSprinting(Z)V"
            )
    )
    private void hookSetSprinting(Player instance, boolean sprinting) {
        if (!MinecraftInstance.XPowerClient.moduleManager.getModule(KeepSprint.class).getState()) {
            instance.setSprinting(sprinting);
        }
    }
}
