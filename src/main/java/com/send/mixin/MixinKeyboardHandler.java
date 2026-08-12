package com.send.mixin;

import com.send.xpower.events.KeyEvent;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {KeyboardHandler.class},
        priority = 1
)
public class MixinKeyboardHandler {
    @Inject(
            method = {"keyPress"},
            at = {@At("HEAD")}
    )
    private void key(long window, int key, int scancode, int action, int mods, CallbackInfo ci) {
        if (action == 1 && key != -1) {
            MinecraftInstance.XPowerClient.eventManager.callEvent(new KeyEvent(key));
        }
    }
}
