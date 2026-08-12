package com.send.xpower.utils.block;

import net.minecraft.world.level.block.*;

public class BlockUtils {
    public static boolean isValidBlock(Block block) {
        return !(block instanceof LiquidBlock)
                && !(block instanceof AirBlock)
                && !(block instanceof ChestBlock)
                && !(block instanceof FurnaceBlock)
                && !(block instanceof LadderBlock)
                && !(block instanceof TntBlock);
    }
}
