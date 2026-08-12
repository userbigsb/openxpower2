package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.BoolValue;

public class Target extends Module {
    public final BoolValue targetPlayer = new BoolValue("TargetPlayer", true);
    public final BoolValue targetMobs = new BoolValue("TargetMobs", false);
    public final BoolValue targetAnimals = new BoolValue("TargetAnimals", false);
    public final BoolValue targetInvisible = new BoolValue("TargetInvisible", false);
    public final BoolValue targetDead = new BoolValue("TargetDead", false);

    public Target() {
        super("Target", Category.Client);
        this.addValue(this.targetPlayer);
        this.addValue(this.targetMobs);
        this.addValue(this.targetAnimals);
        this.addValue(this.targetInvisible);
        this.addValue(this.targetDead);
    }

    @Override
    public void onEnabled() {
        this.setState(false);
    }
}
