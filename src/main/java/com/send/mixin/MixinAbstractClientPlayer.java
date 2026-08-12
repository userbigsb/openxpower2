package com.send.mixin;

import com.send.xpower.modules.Cape;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = {AbstractClientPlayer.class},
        priority = 1
)
public abstract class MixinAbstractClientPlayer {
    @Inject(
            method = {"getCloakTextureLocation"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void getCape(CallbackInfoReturnable<ResourceLocation> callbackInfoReturnable) {
        Cape cape = MinecraftInstance.XPowerClient.moduleManager.getModule(Cape.class);
        if (cape.getState() && ((AbstractClientPlayer) (Object) this).getUUID().equals(MinecraftInstance.mc.player.getUUID())) {
            callbackInfoReturnable.setReturnValue(cape.getCapeLocation(cape.styleValue.get()));
        }
    }

}
