package com.send.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.events.Render2DEvent;
import com.send.xpower.events.Render3DEvent;
import com.send.xpower.modules.Animations;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = {GameRenderer.class},
        priority = 1
)
public abstract class MixinGameRenderer {
    @Inject(
            method = {"bobHurt"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void bobHurt(PoseStack pMatrixStack, float pPartialTicks, CallbackInfo ci) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).NoHurtCam.get()) {
            ci.cancel();
        }
    }

    @Inject(
            method = {"bobView"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void bobView(PoseStack pMatrixStack, float pPartialTicks, CallbackInfo ci) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).NoBob.get()) {
            ci.cancel();
        }
    }

    @Inject(
            method = {"getFov"},
            at = {@At("RETURN")},
            cancellable = true
    )
    private void onGetFov(CallbackInfoReturnable<Double> cir) {
        Animations animations = MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class);
        if (animations.NoFov.get()) {
            cir.setReturnValue((double) animations.Fov.get());
        }
    }

    @Inject(
            method = {"render"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;F)V"
            )}
    )
    private void onRender2D(float pPartialTicks, long pNanoTime, boolean pRenderLevel, CallbackInfo ci) {
        MinecraftInstance.XPowerClient.eventManager.callEvent(new Render2DEvent());
    }

    @Inject(
            method = {"renderLevel"},
            at = {@At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderHand:Z"
            )}
    )
    public void renderLevel(float partialTicks, long finishTimeNano, PoseStack poseStack, CallbackInfo ci) {
        MinecraftInstance.XPowerClient.eventManager.callEvent(new Render3DEvent(poseStack, partialTicks));
    }
}
