package com.send.mixin;

import com.send.xpower.events.PacketEvent;
import com.send.xpower.modules.AntiKick;
import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.PacketUtils;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.RunningOnDifferentThreadException;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(
        value = {Connection.class},
        priority = 1
)
public abstract class MixinConnection {
    @Shadow
    private Channel channel;
    @Shadow
    private boolean disconnectionHandled;
    @Shadow
    private int receivedPackets;
    @Shadow
    private PacketListener packetListener;

    @Unique
    private static void openxpower$genericsFtw(Packet packet, PacketListener listener) {
        packet.handle(listener);
    }

    @Shadow
    @Nullable
    public abstract Component getDisconnectedReason();

    @Shadow
    public abstract PacketListener getPacketListener();

    @Shadow
    public abstract void disconnect(Component var1);

    /**
     * @author 1
     * @reason 1
     */
    @Overwrite
    protected void channelRead0(ChannelHandlerContext pContext, Packet<?> pPacket) {
        if (this.channel.isOpen()) {
            try {
                PacketEvent packetevent = new PacketEvent(pPacket);
                if (!PacketUtils.noPacket) {
                    MinecraftInstance.XPowerClient.eventManager.callEvent(packetevent);
                }

                if (packetevent.isCancelled()) {
                    return;
                }

                openxpower$genericsFtw(pPacket, this.packetListener);
            } catch (RunningOnDifferentThreadException runningondifferentthreadexception) {
            } catch (ClassCastException classcastexception) {
                this.disconnect(Component.literal("multiplayer.disconnect.invalid_packet"));
            }

            this.receivedPackets++;
        }
    }

    @Inject(
            method = {"sendPacket"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void SendPacket(Packet<?> p_129521_, PacketSendListener p_243246_, CallbackInfo ci) {
        PacketEvent packetevent = new PacketEvent(p_129521_);
        if (!PacketUtils.noPacket) {
            MinecraftInstance.XPowerClient.eventManager.callEvent(packetevent);
        }

        if (packetevent.isCancelled()) {
            ci.cancel();
        }
    }

    /**
     * @author 0
     * @reason 0
     */
    @Overwrite
    public void handleDisconnection() {
        if (this.channel != null && !this.channel.isOpen()) {
            if (!this.disconnectionHandled) {
                this.disconnectionHandled = true;
                PacketListener packetlistener = this.getPacketListener();
                Component component = this.getDisconnectedReason();
                if (packetlistener != null) {
                    packetlistener.onDisconnect((Component) (component != null ? component : Component.translatable("multiplayer.disconnect.generic")));
                }
            }
        }
    }
}
