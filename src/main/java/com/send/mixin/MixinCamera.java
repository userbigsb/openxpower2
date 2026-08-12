package com.send.mixin;

import com.send.xpower.modules.Animations;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = {Camera.class},
        priority = 1
)
public abstract class MixinCamera {
    @Inject(
            at = {@At("HEAD")},
            method = {"getMaxZoom(D)D"},
            cancellable = true
    )
    private void onGetMaxZoom(double desiredCameraDistance, CallbackInfoReturnable<Double> cir) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).CameraNoClip.get()) {
            cir.setReturnValue(desiredCameraDistance);
        }
    }
}
