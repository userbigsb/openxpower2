package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

public class Eagle extends Module {
    public Eagle() {
        super("Eagle", Category.Player);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        mc.options
                .keyShift
                .setDown(mc.level.getBlockState(new BlockPos((int) mc.player.getX(), (int) (mc.player.getY() - 1.0), (int) mc.player.getZ())).getBlock() == Blocks.AIR);
    }

    @Override
    public void onDisabler() {
        mc.options.keyShift.setDown(false);
    }
}
