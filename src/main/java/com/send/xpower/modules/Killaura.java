package com.send.xpower.modules;

import com.send.xpower.XPowerClient;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.AttackEvent;
import com.send.xpower.events.Render3DEvent;
import com.send.xpower.events.StrafeEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.*;
import com.send.xpower.utils.player.rotation.RotationManager;
import com.send.xpower.utils.player.rotation.Vector2f;
import com.send.xpower.utils.timer.MSTimer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Killaura extends Module {
    public final FloatValue Range = new FloatValue("Range", 3.5F, 1.0F, 7.0F);
    public final FloatValue C03Range = new FloatValue("C03Range", 5.0F, 1.0F, 7.0F);
    public final ListValue MoveFix = new ListValue("MoveFix", new String[]{"Old", "Speed", "None"}, "Old");
    public final BoolValue PredictValue = new BoolValue("Predict", true);
    public final BoolValue SilentRotation = new BoolValue("SilentRotation", true);
    public final BoolValue NoUseItem = new BoolValue("NoUseItem", true);
    public final BoolValue VelocityAutoNoHit = new BoolValue("VelocityAutoNoHit", true);
    private final IntValue MinCPS = new IntValue("MinCPS", 8, 1, 20);
    private final IntValue MaxCPS = new IntValue("MaxCPS", 8, 1, 20);
    private final IntValue FakeLagAddCPS = new IntValue("FakeLagAddCPS", 5, 0, 10);
    private final ListValue SwingMode = new ListValue("SwingMode", new String[]{"Normal", "Packet", "None"}, "Normal");
    private final IntValue TurnSpeed = new IntValue("TurnSpeed", 180, 0, 180);
    private final ListValue RotationMode = new ListValue("RotationMode", new String[]{"NCP", "XinkongTest", "XinkongTest2", "None"}, "NCP");
    private final IntValue keepLengthValue = new IntValue("KeepRotation", 0, 0, 20);
    private final BoolValue NoWall = new BoolValue("NoWall", true);
    private final BoolValue AutoDisSilentRotation = new BoolValue("AutoDisSilentRotation", true);
    private final BoolValue NoScaffold = new BoolValue("NoScaffold", true);
    private final ListValue TargetMode = new ListValue("TargetMode", new String[]{"Single", "Switch"}, "Switch");
    private final ListValue priorityValue = new ListValue("Priority", new String[]{"Health", "Distance"}, "Distance");
    private final IntValue SwitchDelay = new IntValue("SwitchDelay", 125, 1, 500);
    public final List<LivingEntity> targets = new ArrayList<>();
    private final MSTimer switchTimer = new MSTimer();
    public LivingEntity AllTarget = null;
    private long lastAttackTime = 0L;
    private int targetIndex = 0;
    private int cps;
    public static Vector2f rotation;

    public Killaura() {
        super("Killaura", Category.Combat, 82);
        this.addValue(this.MinCPS);
        this.addValue(this.MaxCPS);
        this.addValue(this.Range);
        this.addValue(this.C03Range);
        this.addValue(this.FakeLagAddCPS);
        this.addValue(this.NoWall);
        this.addValue(this.MoveFix);
        this.addValue(this.PredictValue);
        this.addValue(this.SwingMode);
        this.addValue(this.SilentRotation);
        this.addValue(this.TurnSpeed);
        this.addValue(this.RotationMode);
        this.addValue(this.TargetMode);
        this.addValue(this.priorityValue);
        this.addValue(this.keepLengthValue);
        this.addValue(this.SwitchDelay);
        this.addValue(this.NoUseItem);
        this.addValue(this.VelocityAutoNoHit);
        this.addValue(this.AutoDisSilentRotation);
        this.addValue(this.NoScaffold);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        this.targets.clear();
        this.cps = RandomUtils.nextInt(this.MinCPS.get(), this.MaxCPS.get());
        if (!XPowerClient.moduleManager.getModule(Blink.class).getState()
                && !XPowerClient.moduleManager.getModule(FreeCam.class).getState()
                && (!this.NoScaffold.get() || !XPowerClient.moduleManager.getModule(Scaffold.class).getState())
                && mc.level != null
                && mc.player != null
                && (!this.NoUseItem.get() || !mc.player.isUsingItem())
                && !mc.player.isDeadOrDying()) {
            if (this.AutoDisSilentRotation.get()) {
                this.SilentRotation
                        .set(!XPowerClient.moduleManager.getModule(FakeLag.class).getState() && !XPowerClient.moduleManager.getModule(Timer.class).getState());
            }

            for (Entity entity : mc.level.entitiesForRendering()) {
                if (!AntiBot.botName.contains(entity.getName().getString()) && this.isValidTarget(entity) && entity instanceof LivingEntity) {
                    LivingEntity livingentity = (LivingEntity) entity;
                    if (EntityUtils.isTargetTypeValid(entity, true, true, true) && (!RaycastUtils.isWallBetween(entity) || !this.NoWall.get())) {
                        this.targets.add(livingentity);
                    }
                }
            }

            String s = this.priorityValue.get().toLowerCase();
            switch (s) {
                case "health":
                    this.targets.sort(Comparator.comparingDouble(LivingEntity::getHealth));
                    break;
                case "distance":
                    this.targets.sort(Comparator.comparingDouble(e -> (double) mc.player.distanceTo(e)));
            }

            if (!this.targets.isEmpty() && mc.player != null) {
                s = this.TargetMode.get().toLowerCase();
                switch (s) {
                    case "switch":
                        if (this.switchTimer.hasTimePassed((long) this.SwitchDelay.get())) {
                            this.switchTimer.reset();
                            this.targetIndex = (this.targetIndex + 1) % this.targets.size();
                        }

                        this.AllTarget = this.targets.get(this.targetIndex);
                        break;
                    case "multi":
                        for (int i = 0; i < Math.min(this.targets.size(), 8); i++) {
                            this.attackTarget(this.targets.get(i));
                        }

                        return;
                    case "single":
                        this.AllTarget = this.targets.get(0);
                }

                if (this.AllTarget != null) {
                    String s1 = this.RotationMode.get().toLowerCase();

                    rotation = com.send.xpower.utils.player.rotation.RotationUtils.getRotations(AllTarget);

                    this.attackTarget(this.AllTarget);
                }
            } else {
                this.AllTarget = null;
                rotation = null;
            }
        } else {
            if (this.AllTarget != null) {
                this.AllTarget = null;
            }
            rotation = null;
        }
    }

    //@EventTarget
    //private void onStrafe(StrafeEvent event) {
    //    if (RotationUtils.targetRotation != null && this.SilentRotation.get() && this.AllTarget != null) {
    //        String s = this.MoveFix.get().toLowerCase();
    //        switch (s) {
    //            case "old":
    //            case "speed":
    //                event.setYaw(RotationUtils.targetRotation.getYaw());
    //        }
    //    }
    //}

    private void attackTarget(LivingEntity target) {
        long i = System.currentTimeMillis();
        if (XPowerClient.moduleManager.getModule(FakeLag.class).getState() || XPowerClient.moduleManager.getModule(Timer.class).getState()) {
            this.cps = this.cps + this.FakeLagAddCPS.get();
        }

        if (i - this.lastAttackTime >= (long) (1000 / this.cps)) {
            if (this.VelocityAutoNoHit.get() && XPowerClient.moduleManager.getModule(Velocity.class).velocityInput && mc.hitResult.getType() == HitResult.Type.MISS) {
                return;
            }

            XPowerClient.eventManager.callEvent(new AttackEvent(target));
            mc.player.connection.send(OldNaming.C02PacketUseEntity(target));
            String s = this.SwingMode.get().toLowerCase();
            switch (s) {
                case "normal":
                    mc.player.swing(InteractionHand.MAIN_HAND);
                    break;
                case "packet":
                    mc.player.connection.send(OldNaming.C0APacketAnimation(InteractionHand.MAIN_HAND));
            }

            this.lastAttackTime = i;
        }
    }

    private boolean isValidTarget(Entity entity) {
        if (entity instanceof LivingEntity livingentity
                && mc.player.distanceTo(entity)
                < (
                XPowerClient.moduleManager.getModule(Stuck.class).getState()
                        ? this.C03Range.get()
                        : (mc.player.isVehicle() ? this.C03Range.get() : this.Range.get())
        )
                && entity.getId() != mc.player.getId()
                && !livingentity.isDeadOrDying()) {
            return true;
        }

        return false;
    }

    @Override
    public void onDisabler() {
        this.AllTarget = null;
        this.targets.clear();
        rotation = null;
    }

    @Override
    public String getTag() {
        return "Range "
                + (
                XPowerClient.moduleManager.getModule(Stuck.class).getState()
                        ? this.C03Range.get()
                        : (mc.player.isVehicle() ? this.C03Range.get() : this.Range.get())
        )
                + " CPS "
                + this.cps;
    }
}
