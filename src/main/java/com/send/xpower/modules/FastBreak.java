package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.TickEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.utils.OldNaming;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;

public class FastBreak extends Module {
    private final FloatValue breakDamage = new FloatValue("BreakDamage", 0.65F, -1.0F, 1.0F);
    private final BoolValue GrimFastBreak = new BoolValue("GrimFastBreak", false);
    private final BoolValue PlayerBreaker = new BoolValue("PlayerBreaker", false);
    private final BoolValue BedBreaker = new BoolValue("BedBreaker", false);

    public FastBreak() {
        super("FastBreak", Category.World);
        this.addValue(this.breakDamage);
        this.addValue(this.GrimFastBreak);
        this.addValue(this.PlayerBreaker);
        this.addValue(this.BedBreaker);
    }

    @EventTarget
    private void onTick(TickEvent event) {
        if (mc.gameMode != null) {
            mc.gameMode.destroyDelay = 0;
            if (mc.gameMode.destroyProgress > this.breakDamage.get() && this.PlayerBreaker.get()) {
                mc.gameMode.destroyProgress = 1.0F;
            }

            BedBreaker bedbreaker = XPowerClient.moduleManager.getModule(BedBreaker.class);
            if (bedbreaker.destroyProgress > this.breakDamage.get() && this.BedBreaker.get()) {
                bedbreaker.destroyProgress = 1.0F;
            }
        }
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        if (event.getPacket() instanceof ServerboundPlayerActionPacket serverboundplayeractionpacket
                && serverboundplayeractionpacket.getAction() == Action.STOP_DESTROY_BLOCK
                && this.GrimFastBreak.get()) {
            mc.player
                    .connection
                    .send(
                            OldNaming.C07PacketPlayerDigging(
                                    Action.ABORT_DESTROY_BLOCK, serverboundplayeractionpacket.getPos().offset(0, 500, 0), serverboundplayeractionpacket.getDirection()
                            )
                    );
        }
    }
}
