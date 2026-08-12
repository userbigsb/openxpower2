package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.MoveUtils;
import net.minecraft.world.phys.Vec3;

public class Fly extends Module {
    private final ListValue modeValue = new ListValue("Mode", new String[]{"Vanilla", "SmoothVanilla", "Jetpack", "Grim"}, "Vanilla");
    private final FloatValue vanillaSpeedValue = new FloatValue("VanillaSpeed", 2.0F, 0.0F, 5.0F);
    private final BoolValue autoNoMove = new BoolValue("AutoNoMove", true);
    private final BoolValue autoDisablerFly = new BoolValue("AutoDisablerFly", true);

    public Fly() {
        super("Fly", Category.Movement);
        this.addValue(this.modeValue);
        this.addValue(this.vanillaSpeedValue);
        this.addValue(this.autoNoMove);
        this.addValue(this.autoDisablerFly);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (!XPowerClient.isStarting && mc.player != null) {
            String s = this.modeValue.get().toLowerCase();
            switch (s) {
                case "vanilla":
                    mc.player.getAbilities().flying = false;
                    mc.player.setDeltaMovement(Vec3.ZERO);
                    if (mc.options.keyJump.isDown()) {
                        mc.player.setDeltaMovement(mc.player.getDeltaMovement().add(0.0, (double) this.vanillaSpeedValue.get(), 0.0));
                    }

                    if (mc.options.keyShift.isDown()) {
                        mc.player.setDeltaMovement(mc.player.getDeltaMovement().add(0.0, (double) (-this.vanillaSpeedValue.get()), 0.0));
                    }

                    MoveUtils.strafe(this.vanillaSpeedValue.get());
                    break;
                case "smoothvanilla":
                    mc.player.getAbilities().flying = true;
                    break;
                case "jetpack":
                    if (mc.options.keyJump.isDown()) {
                        mc.player.setDeltaMovement(mc.player.getDeltaMovement().add(0.0, 0.15, 0.0));
                        mc.player.setDeltaMovement(new Vec3(mc.player.getDeltaMovement().x * 1.1, mc.player.getDeltaMovement().y, mc.player.getDeltaMovement().z * 1.1));
                    }
            }
        }
    }

    @EventTarget
    private void onMotion(MotionEvent event) {
        if (!XPowerClient.isStarting && mc.player != null) {
            String s = this.modeValue.get().toLowerCase();
            byte b0 = -1;
            switch (s.hashCode()) {
                case 3181391:
                    if (s.equals("grim")) {
                        b0 = 0;
                    }
                default:
                    switch (b0) {
                        case 0:
                            if (event.getType() == EventType.PRE) {
                                mc.player.setPos(mc.player.getX() + 1152.0, mc.player.getY(), mc.player.getZ());
                            } else if (event.getType() == EventType.POST) {
                                mc.player.setPos(mc.player.getX() - 1152.0, mc.player.getY(), mc.player.getZ());
                            }
                    }
            }
        }
    }

    @Override
    public String getTag() {
        return this.modeValue.get();
    }

    @Override
    public void onDisabler() {
        if (!XPowerClient.isStarting && mc.player != null) {
            if (this.autoNoMove.get()) {
                MoveUtils.stopMove();
            }

            if (this.autoDisablerFly.get()) {
                mc.player.getAbilities().flying = false;
            }
        }
    }
}
