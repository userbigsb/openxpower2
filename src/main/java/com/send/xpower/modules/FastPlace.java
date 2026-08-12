package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.IntValue;

public class FastPlace extends Module {
    public final IntValue delay = new IntValue("Delay", 1, 0, 4);
    public final BoolValue onlyBlock = new BoolValue("OnlyBlock", true);
    public final BoolValue DestroyingReTurn = new BoolValue("DestroyingReTurn", false);

    public FastPlace() {
        super("FastPlace", Category.Player, 90);
        this.addValue(this.delay);
        this.addValue(this.onlyBlock);
        this.addValue(this.DestroyingReTurn);
    }

    @Override
    public String getTag() {
        return "Delay: " + this.delay.get();
    }
}
