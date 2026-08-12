package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.ShutdownEvent;
import com.send.xpower.events.TickEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.ListValue;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class FullBright extends Module {

    public FullBright() {
        super("FullBright", Category.Render);
    }


    @Override
    public void onDisabler() {
            if (mc.player != null) {
                mc.player.removeEffect(MobEffects.NIGHT_VISION);
            }
    }

    @EventTarget
    private void onTick(TickEvent event) {
        if (this.state) {
                    if (mc.player != null) {
                        mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1337, 1));
                    }
            }
        }
    }
