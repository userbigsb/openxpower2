package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.BoolValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class Teams extends Module {
    private static final BoolValue HeypixelBW = new BoolValue("HeypixelBW", false);
    private static final BoolValue HeypixelSW = new BoolValue("HeypixelSW", false);

    public Teams() {
        super("Teams", Category.Misc);
        this.addValue(HeypixelBW);
        this.addValue(HeypixelSW);
    }

    public static boolean isInYourTeam(Entity entity) {
        if (mc.player == null || !XPowerClient.moduleManager.getModule(Teams.class).state || !(entity instanceof Player)) {
            return false;
        } else if (HeypixelBW.get()) {
            String[] astring = entity.getDisplayName().getString().split(" ");
            String[] astring1 = mc.player.getDisplayName().getString().split(" ");
            return astring.length > 1 && astring1.length > 1 && astring[0].equals(astring1[0]);
        } else {
            return HeypixelSW.get() ? entity.getDisplayName().getStyle().getColor() == mc.player.getDisplayName().getStyle().getColor() : false;
        }
    }
}
