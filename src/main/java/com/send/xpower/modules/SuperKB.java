package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.AttackEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.MoveUtils;
import com.send.xpower.utils.OldNaming;
import com.send.xpower.utils.timer.MSTimer;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.entity.LivingEntity;

public class SuperKB extends Module {
    private final IntValue hurtTimeValue = new IntValue("HurtTime", 10, 0, 10);
    private final ListValue modeValue = new ListValue("Mode", new String[]{"SprintPacket", "SneakPacket", "Packet", "W-Tap"}, "W-Tap");
    private final BoolValue OnlyGround = new BoolValue("OnlyGround", false);
    private final BoolValue OnlyMove = new BoolValue("OnlyMove", false);
    private final BoolValue NoMove = new BoolValue("NoMove", false);
    private final BoolValue NoTimer = new BoolValue("NoTimer", false);
    private final IntValue delayValue = new IntValue("Delay", 100, 0, 500);
    private final BoolValue AutoSetSprint = new BoolValue("AutoSetSprint", false);
    private final MSTimer timer = new MSTimer();

    public SuperKB() {
        super("SuperKB", Category.Combat);
        this.addValue(this.hurtTimeValue);
        this.addValue(this.modeValue);
        this.addValue(this.OnlyGround);
        this.addValue(this.OnlyMove);
        this.addValue(this.NoMove);
        this.addValue(this.NoTimer);
        this.addValue(this.delayValue);
        this.addValue(this.AutoSetSprint);
    }

    @EventTarget
    private void onAttack(AttackEvent event) {
        LivingEntity livingentity = (LivingEntity) event.getTarget();
        if (livingentity.hurtTime <= this.hurtTimeValue.get()
                && mc.player != null
                && this.timer.hasTimePassed((long) this.delayValue.get())
                && (!this.OnlyGround.get() || mc.player.onGround())
                && (!this.OnlyMove.get() || MoveUtils.isMoving())
                && (!this.NoMove.get() || !MoveUtils.isMoving())
                && (!XPowerClient.moduleManager.getModule(Timer.class).getState() || !this.NoTimer.get())) {
            String s = this.modeValue.get().toLowerCase();
            switch (s) {
                case "sprintpacket":
                    if (mc.player.isSprinting()) {
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                    }

                    mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                    mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                    mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                    if (this.AutoSetSprint.get()) {
                        mc.player.setSprinting(true);
                    }
                    break;
                case "sneakpacket":
                    if (!MoveUtils.isMoving()) {
                        if (mc.player.isSprinting()) {
                            mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                        }

                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                        if (this.AutoSetSprint.get()) {
                            mc.player.setSprinting(true);
                        }

                        return;
                    }

                    if (mc.player.isSprinting()) {
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                    }

                    mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                    mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                    if (this.AutoSetSprint.get()) {
                        mc.player.setSprinting(true);
                    }
                    break;
                case "packet":
                    mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                    mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                    break;
                case "w-tap":
                    if (mc.player.isSprinting()) {
                        mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                    }

                    mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                    if (this.AutoSetSprint.get()) {
                        mc.player.setSprinting(true);
                    }
            }

            this.timer.reset();
        }
    }
}
