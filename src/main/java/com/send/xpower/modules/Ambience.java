package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.TickEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;

public class Ambience extends Module {
    private final ListValue timeModeValue = new ListValue("Time", new String[]{"Static", "Cycle"}, "Static");
    private final IntValue cycleSpeedValue = new IntValue("CycleSpeed", 1, -24, 24);
    private final IntValue worldTimeValue = new IntValue("Time", 12000, 0, 24000);
    private final ListValue weatherModeValue = new ListValue("Weather", new String[]{"Clear", "Rain", "NoModification"}, "Clear");
    private final FloatValue rainStrengthValue = new FloatValue("RainStrength", 0.1F, 0.01F, 1.0F);
    private long timeCycle = 0L;

    public Ambience() {
        super("Ambience", Category.Render);
        this.addValue(this.timeModeValue);
        this.addValue(this.cycleSpeedValue);
        this.addValue(this.worldTimeValue);
        this.addValue(this.weatherModeValue);
        this.addValue(this.rainStrengthValue);
    }

    @Override
    public void onEnabled() {
        this.timeCycle = 0L;
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        if (event.getPacket() instanceof ClientboundSetTimePacket) {
            event.setCancelled(true);
        }
    }

    @EventTarget
    private void onTick(TickEvent event) {
        if (mc.level != null) {
            if (this.timeModeValue.get().equalsIgnoreCase("Static")) {
                mc.level.setDayTime((long) this.worldTimeValue.get());
            } else {
                mc.level.setDayTime(this.timeCycle);
                this.timeCycle = this.timeCycle + (long) this.cycleSpeedValue.get() * 10L;
                if (this.timeCycle >= 24000L) {
                    this.timeCycle = 0L;
                } else if (this.timeCycle < 0L) {
                    this.timeCycle = 24000L;
                }
            }

            if (!this.weatherModeValue.get().equalsIgnoreCase("NoModification")) {
                mc.level.setRainLevel(this.weatherModeValue.get().equalsIgnoreCase("Clear") ? 0.0F : this.rainStrengthValue.get());
            }
        }
    }
}
