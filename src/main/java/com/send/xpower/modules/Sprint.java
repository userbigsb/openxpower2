package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import net.minecraft.world.effect.MobEffects;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", Category.Movement);
    }

    public boolean isSprint() {
        if (mc.player != null && this.getState()) {
            return (!mc.player.isInWater() || mc.player.isUnderWater())
                    && !mc.player.isInLava()
                    && mc.options.keyUp.isDown()
                    && !mc.options.keyDown.isDown()
                    && !mc.player.hasEffect(MobEffects.BLINDNESS)
                    ? true
                    : XPowerClient.moduleManager.getModule(GuiMove.class).shouldHandleInputs() && mc.screen != null;
        } else {
            return false;
        }
    }
}
