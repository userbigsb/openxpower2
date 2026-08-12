package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.TickEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.EntityUtils;
import com.send.xpower.utils.OldNaming;
import com.send.xpower.utils.RaycastUtils;
import com.send.xpower.utils.player.rotation.RotationUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class Velocity extends Module {
    private final ListValue ModeValue = new ListValue("Mode", new String[]{"Simple", "Reduce"}, "Reduce");
    private final ListValue AttackMotionValue = new ListValue("AttackMotionValue", new String[]{"Pre", "Post", "Update", "Tick"}, "Update");
    private final IntValue AttackValue = new IntValue("Attack", 5, 0, 20);
    private final IntValue HurtTime = new IntValue("HurtTime", 0, 0, 10);
    private final BoolValue SprintValue = new BoolValue("Sprint", true);
    private final FloatValue noXZ = new FloatValue("NoXZ", 0.6F, 0.0F, 1.0F);
    private final BoolValue NoUseItem = new BoolValue("NoUseItem", true);
    private final BoolValue NoFakeLag = new BoolValue("NoFakeLag", true);
    private final BoolValue NoBedBreaker = new BoolValue("NoBedBreaker", true);
    private final BoolValue NoScaffold = new BoolValue("NoScaffold", true);
    private final BoolValue AutoFindTarget = new BoolValue("AutoFindTarget", true);
    private final BoolValue ReturnFindTeams = new BoolValue("ReturnFindTeams", true);
    public boolean velocityInput = false;

    public Velocity() {
        super("Velocity", Category.Combat);
        this.addValue(this.ModeValue);
        this.addValue(this.AttackMotionValue);
        this.addValue(this.AttackValue);
        this.addValue(this.HurtTime);
        this.addValue(this.SprintValue);
        this.addValue(this.noXZ);
        this.addValue(this.NoUseItem);
        this.addValue(this.NoFakeLag);
        this.addValue(this.NoBedBreaker);
        this.addValue(this.NoScaffold);
        this.addValue(this.AutoFindTarget);
        this.addValue(this.ReturnFindTeams);
    }

    @Override
    public String getTag() {
        return this.ModeValue.get();
    }

    @Override
    public void onDisabler() {
        if (mc.player != null) {
            mc.player.getAbilities().setFlyingSpeed(0.02F);
        }

        this.velocityInput = false;
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (mc.player != null && !mc.player.isInWater() && !mc.player.isInLava()) {
            if (this.ModeValue.get().equalsIgnoreCase("reduce") && this.velocityInput && mc.player.hurtTime == 0) {
                this.velocityInput = false;
            }

            if (this.AttackMotionValue.get().equalsIgnoreCase("update")) {
                this.setVelocityInput();
            }
        }
    }

    @EventTarget
    private void onMotion(MotionEvent event) {
        if (mc.player != null) {
            String s = this.AttackMotionValue.get().toLowerCase();
            switch (s) {
                case "pre":
                    if (event.getType() == EventType.PRE) {
                        this.setVelocityInput();
                    }
                    break;
                case "post":
                    if (event.getType() == EventType.POST) {
                        this.setVelocityInput();
                    }
            }
        }
    }

    @EventTarget
    private void onTick(TickEvent event) {
        if (mc.player != null) {
            if (this.AttackMotionValue.get().equalsIgnoreCase("tick")) {
                this.setVelocityInput();
            }
        }
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (mc.player != null && mc.level != null) {
            if (packet instanceof ClientboundSetEntityMotionPacket clientboundsetentitymotionpacket) {
                if (mc.level.getEntity(clientboundsetentitymotionpacket.getId()) != mc.player) {
                    return;
                }

                String s = this.ModeValue.get().toLowerCase();
                switch (s) {
                    case "simple":
                        event.setCancelled(true);
                        break;
                    case "reduce":
                        if (mc.player.isSpectator()
                                || XPowerClient.moduleManager.getModule(Timer.class).getState()
                                || XPowerClient.moduleManager.getModule(Stuck.class).getState()
                                || mc.player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                                || this.NoUseItem.get() && mc.player.isUsingItem()
                                || this.NoFakeLag.get() && XPowerClient.moduleManager.getModule(FakeLag.class).getState()
                                || this.NoBedBreaker.get()
                                && XPowerClient.moduleManager.getModule(BedBreaker.class).getState()
                                && XPowerClient.moduleManager.getModule(BedBreaker.class).pos != null
                                || this.NoScaffold.get() && XPowerClient.moduleManager.getModule(Scaffold.class).getState()) {
                            return;
                        }

                        this.velocityInput = true;
                }
            }
        }
    }

    private void setVelocityInput() {
        if (this.ModeValue.get().equalsIgnoreCase("reduce") && this.velocityInput && mc.player != null) {
            Killaura killaura = XPowerClient.moduleManager.getModule(Killaura.class);
            if (killaura.getState() && killaura.AllTarget != null) {
                if (mc.player.hurtTime <= this.HurtTime.get()) {
                    for (int i = 0; i < this.AttackValue.get(); i++) {
                        mc.player.connection.send(OldNaming.C02PacketUseEntity(killaura.AllTarget));
                        mc.player.connection.send(OldNaming.C0APacketAnimation(InteractionHand.MAIN_HAND));
                        if (this.SprintValue.get() && !mc.player.isSprinting()) {
                            if (mc.player.isSprinting()) {
                                mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                            }

                            mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                            mc.player.setSprinting(true);
                        }

                        mc.player.setDeltaMovement(mc.player.getDeltaMovement().multiply((double) this.noXZ.get(), 1.0, (double) this.noXZ.get()));
                    }

                    this.velocityInput = false;
                }
            } else if (this.AutoFindTarget.get()) {
                Entity entity = null;
                double d0 = Double.MAX_VALUE;

                for (Entity entity1 : mc.level.entitiesForRendering()) {
                    if (entity1 instanceof LivingEntity) {
                        double d1 = (double) mc.player.distanceTo(entity1);
                        if (d1 <= (double) killaura.Range.get()
                                && entity1 != mc.player
                                && EntityUtils.isTargetTypeValid(entity1, false, this.ReturnFindTeams.get(), this.ReturnFindTeams.get())
                                && !RaycastUtils.isWallBetween(entity1)
                                && d1 < d0) {
                            d0 = d1;
                            entity = entity1;
                        }
                    }
                }

                if (entity != null) {
                    for (int j = 0; j < this.AttackValue.get(); j++) {
                        mc.player.connection.send(OldNaming.C02PacketUseEntity(entity));
                        mc.player.connection.send(OldNaming.C0APacketAnimation(InteractionHand.MAIN_HAND));
                        if (this.SprintValue.get()) {
                            if (mc.player.isSprinting()) {
                                mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.STOP_SPRINTING));
                            }

                            mc.player.connection.send(OldNaming.C0BPacketEntityAction(mc.player, Action.START_SPRINTING));
                            mc.player.setSprinting(true);
                        }

                        mc.player.setDeltaMovement(mc.player.getDeltaMovement().multiply((double) this.noXZ.get(), 1.0, (double) this.noXZ.get()));
                    }

                    this.velocityInput = false;
                }
            }
        }
    }
}
