package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;

public class AutoClip extends Module {
    private final BoolValue AutoDisablerFly = new BoolValue("AutoDisablerFly", true);

    public AutoClip() {
        super("AutoClip", Category.Player);
        this.addValue(this.AutoDisablerFly);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (mc.player.getAbilities().flying) {
            mc.player.setPos(mc.player.getX(), mc.player.getY() + 4.0, mc.player.getZ());
            if (this.AutoDisablerFly.get()) {
                mc.player.getAbilities().flying = false;
            }
        }
    }
}
