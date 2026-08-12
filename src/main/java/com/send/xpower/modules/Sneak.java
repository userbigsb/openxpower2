package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.MoveUtils;
import com.send.xpower.utils.OldNaming;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;

public class Sneak extends Module {
    private final ListValue modeValue = new ListValue("Mode", new String[]{"Key", "Switch"}, "Packet");
    private final BoolValue stopMoveValue = new BoolValue("StopMove", false);

    public Sneak() {
        super("Sneak", Category.Player);
        this.addValue(this.modeValue);
    }

    @EventTarget
    private void onMotion(MotionEvent event) {
        if (this.stopMoveValue.get() && MoveUtils.isMoving()) {
            this.onDisabler();
        } else {
            String s = this.modeValue.get();
            switch (s) {
                case "Key":
                    mc.options.keyShift.setDown(true);
                    break;
                case "Switch":
                    if (event.getType() == EventType.PRE) {
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.PRESS_SHIFT_KEY));
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.RELEASE_SHIFT_KEY));
                    }

                    if (event.getType() == EventType.POST) {
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.RELEASE_SHIFT_KEY));
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.PRESS_SHIFT_KEY));
                    }
            }
        }
    }

    @Override
    public void onDisabler() {
        if (mc.player != null) {
            String s = this.modeValue.get();
            switch (s) {
                case "Packet":
                case "Switch":
                    mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.RELEASE_SHIFT_KEY));
                    break;
                case "Key":
                    mc.options.keyShift.setDown(false);
            }
        }
    }
}
