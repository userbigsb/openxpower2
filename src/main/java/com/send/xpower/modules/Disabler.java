package com.send.xpower.modules;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.utils.PacketUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;

public class Disabler extends Module {
    private final BoolValue NoBadPacketsA = new BoolValue("NoBadPacketsA", true);
    private final BoolValue NoBadPacketsF = new BoolValue("NoBadPacketsF", true);
    private final BoolValue DeBug = new BoolValue("DeBug", false);
    private boolean lastSprinting = false;
    private float prevSlot = -1.0F;

    public Disabler() {
        super("Disabler", Category.Client);
        this.addValue(this.NoBadPacketsA);
        this.addValue(this.NoBadPacketsF);
        this.addValue(this.DeBug);
    }

    @Override
    public void onEnabled() {
        this.prevSlot = -1.0F;
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (mc.player != null && !mc.isLocalServer()) {
            if (this.NoBadPacketsA.get() && packet instanceof ServerboundSetCarriedItemPacket serverboundsetcarrieditempacket) {
                if ((float) serverboundsetcarrieditempacket.getSlot() == this.prevSlot) {
                    event.setCancelled(true);
                    if (this.DeBug.get()) {
                        Chat.print("[" + "XPowerClient" + "] NoBadPacketsA");
                    }
                } else {
                    this.prevSlot = (float) serverboundsetcarrieditempacket.getSlot();
                }
            }

            if (this.NoBadPacketsF.get()) {
                if (XPowerClient.moduleManager.getModule(Blink.class).getState()) {
                    return;
                }

                if (packet instanceof ServerboundPlayerCommandPacket serverboundplayercommandpacket) {
                    if (serverboundplayercommandpacket.getAction() == Action.START_SPRINTING) {
                        if (this.lastSprinting) {
                            PacketUtils.sendPacket(new ServerboundPlayerCommandPacket(mc.player, Action.STOP_SPRINTING));
                        }

                        this.lastSprinting = true;
                        if (this.DeBug.get()) {
                            Chat.print("[" + "XPowerClient" + "] NoBadPacketsF A");
                        }
                    } else if (serverboundplayercommandpacket.getAction() == Action.STOP_SPRINTING) {
                        if (!this.lastSprinting) {
                            PacketUtils.sendPacket(new ServerboundPlayerCommandPacket(mc.player, Action.START_SPRINTING));
                        }

                        this.lastSprinting = false;
                        if (this.DeBug.get()) {
                            Chat.print("[" + "XPowerClient" + "] NoBadPacketsF B");
                        }
                    }
                }
            }
        }
    }
}
