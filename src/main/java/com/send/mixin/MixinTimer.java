package com.send.mixin;

import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.Timer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
        value = {Timer.class},
        priority = 1
)
public class MixinTimer {
    @Shadow
    public float tickDelta;
    @Shadow
    public float partialTick;
    @Shadow
    private long lastMs;
    @Shadow
    @Final
    private float msPerTick;

    /**
     * @author
     * @reason
     */
    @Overwrite
    public int advanceTime(long currentTimeMillis) {
        this.tickDelta = (float) (currentTimeMillis - this.lastMs) / this.msPerTick * this.getTimerSpeed();
        this.lastMs = currentTimeMillis;
        this.partialTick = this.partialTick + this.tickDelta;
        int i = (int) this.partialTick;
        this.partialTick -= (float) i;
        return i;
    }

    private float getTimerSpeed() {
        try {
            return MinecraftInstance.XPowerClient.moduleManager.getModule(com.send.xpower.modules.Timer.class).getState()
                    ? com.send.xpower.modules.Timer.timerSpeed
                    : 1.0F;
        } catch (NullPointerException nullpointerexception) {
            return 1.0F;
        }
    }
}
