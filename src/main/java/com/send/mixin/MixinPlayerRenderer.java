package com.send.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.modules.Animations;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {PlayerRenderer.class},
        priority = 1
)
public abstract class MixinPlayerRenderer {
    @Inject(
            method = {"render*"},
            at = {@At("HEAD")}
    )
    protected void render(
            AbstractClientPlayer entityLivingBaseIn,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            CallbackInfo callbackInfo
    ) {
        Animations animations = MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class);
        if (animations.PlayerSize.get()) {
            if (entityLivingBaseIn.equals(MinecraftInstance.mc.player)) {
                poseStack.scale(animations.PlayerSizeValue.get(), animations.PlayerSizeValue.get(), animations.PlayerSizeValue.get());
            } else if (animations.PlayerSizeAllplayer.get()) {
                poseStack.scale(animations.PlayerSizeValue.get(), animations.PlayerSizeValue.get(), animations.PlayerSizeValue.get());
            }
        }
    }
}
