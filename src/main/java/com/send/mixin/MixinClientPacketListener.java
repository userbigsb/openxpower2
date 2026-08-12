package com.send.mixin;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.events.ChatEvent;
import com.send.xpower.modules.AntiKick;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {ClientPacketListener.class},
        priority = 1
)
public abstract class MixinClientPacketListener {
    @Inject(
            method = {"onDisconnect"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onDisconnect(Component reason, CallbackInfo ci) {
        AntiKick antikick = MinecraftInstance.XPowerClient.moduleManager.getModule(AntiKick.class);
        antikick.setSkickchat(reason.getString());
        if (MinecraftInstance.mc.level != null && MinecraftInstance.mc.player != null && antikick.getState()) {
            antikick.setKick(true);
            if (antikick.kickchat.get()) {
                Chat.print("[AntiKick] 你已被此服务器踢出");
                Chat.print("[AntiKick]");
                Chat.print(reason.getString());
            }

            if (!(MinecraftInstance.mc.screen instanceof LevelLoadingScreen)) {
                ci.cancel();
            } else {
                MinecraftInstance.mc.setScreen(null);
            }
        }
    }
    @Inject(
            method = {"sendChat"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onChat(String message, CallbackInfo ci) {
        ChatEvent chatevent = new ChatEvent(message);
        MinecraftInstance.XPowerClient.eventManager.callEvent(chatevent);
        if (chatevent.isCancelled()) {
            ci.cancel();
        }
    }
}
