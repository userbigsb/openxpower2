package com.send.mixin;

import com.send.xpower.modules.Animations;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {ParticleEngine.class},
        priority = 1
)
public class MixinParticleEngine {
    @Inject(
            method = {"crack"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void removeBlockBreakingParticles(BlockPos pPos, Direction pSide, CallbackInfo ci) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).noBlockDestroyParticles.get()) {
            ci.cancel();
        }
    }

    @Inject(
            method = {"destroy"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void BlockBreakingParticles(BlockPos pPos, BlockState pState, CallbackInfo ci) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).noBlockDestroyParticles.get()) {
            ci.cancel();
        }
    }

    @Inject(
            method = {"add"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onAddParticle(Particle pEffect, CallbackInfo ci) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).NoParticles.get()) {
            ci.cancel();
        }
    }
}
