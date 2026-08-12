package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.TickEvent;
import com.send.xpower.events.event.EventTarget;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class AntiBlind extends Module {
    public AntiBlind() {
        super("AntiBlind", Category.Player);
    }

    @EventTarget
    private void onTick(TickEvent event) {
        if (mc.player != null && mc.level != null) {
            for (MobEffectInstance mobeffectinstance : mc.player.getActiveEffects()) {
                if (mobeffectinstance.getEffect().equals(MobEffects.CONFUSION) || mobeffectinstance.getEffect().equals(MobEffects.BLINDNESS)) {
                    mc.player.removeEffect(mobeffectinstance.getEffect());
                }
            }
        }
    }
}
