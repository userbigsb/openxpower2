package com.send.mixin;

import com.send.xpower.XPowerClient;
import com.send.xpower.events.AttackEvent;
import com.send.xpower.events.ClickBlockEvent;
import com.send.xpower.events.PositionItemEvent;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = {MultiPlayerGameMode.class},
        priority = 1
)
public class MixinMultiPlayerGameMode {
    @Inject(
            method = {"startDestroyBlock"},
            at = {@At("HEAD")}
    )
    private void onClickBlock1(BlockPos pos, Direction pFace, CallbackInfoReturnable<Boolean> cir) {
        MinecraftInstance.XPowerClient.eventManager.callEvent(new ClickBlockEvent(pos));
    }

    @Redirect(
            method = {"useItem"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V",
                    ordinal = 0
            )
    )
    public void onSendPacket(ClientPacketListener instance, Packet<?> pPacket) {
        PositionItemEvent event = new PositionItemEvent(pPacket);
        XPowerClient.Instance.eventManager.callEvent(event);
    }

    @Inject(
            method = {"continueDestroyBlock"},
            at = {@At("HEAD")}
    )
    private void onClickBlock2(BlockPos pos, Direction pFace, CallbackInfoReturnable<Boolean> cir) {
        MinecraftInstance.XPowerClient.eventManager.callEvent(new ClickBlockEvent(pos));
    }

    @Inject(
            method = {"attack"},
            at = {@At("HEAD")}
    )
    private void onAttack(Player player, Entity target, CallbackInfo ci) {
        MinecraftInstance.XPowerClient.eventManager.callEvent(new AttackEvent(target));
    }
}
