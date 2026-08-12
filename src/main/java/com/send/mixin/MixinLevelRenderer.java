package com.send.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.modules.Animations;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {LevelRenderer.class},
        priority = 1
)
public class MixinLevelRenderer {
    @Inject(
            method = {"renderEntity"},
            at = {@At("HEAD")}
    )
    private void renderEntity1(
            Entity pEntity,
            double pCamX,
            double pCamY,
            double pCamZ,
            float pPartialTick,
            PoseStack pPoseStack,
            MultiBufferSource pBufferSource,
            CallbackInfo ci
    ) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).Chams.get()) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(1.0F, -1000000.0F);
        }
    }

    @Inject(
            method = {"renderEntity"},
            at = {@At("RETURN")}
    )
    private void renderEntity2(
            Entity pEntity,
            double pCamX,
            double pCamY,
            double pCamZ,
            float pPartialTick,
            PoseStack pPoseStack,
            MultiBufferSource pBufferSource,
            CallbackInfo ci
    ) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).Chams.get()) {
            RenderSystem.polygonOffset(1.0F, 1000000.0F);
            RenderSystem.disablePolygonOffset();
        }
    }
}
