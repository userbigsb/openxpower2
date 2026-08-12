package com.send.xpower.utils.item;

import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ItemUtils extends MinecraftInstance {
    public static int findItem(int startSlot, int endSlot, Item item) {
        Player player = mc.player;
        if (player == null) {
            return -1;
        } else {
            for (int i = startSlot; i < endSlot; i++) {
                ItemStack itemstack = player.getInventory().getItem(i);
                if (itemstack.getItem().equals(item)) {
                    return i;
                }
            }

            return -1;
        }
    }

    public static boolean hasSpaceHotbar() {
        for (int i = 0; i < 9; i++) {
            ItemStack itemstack = mc.player.getInventory().getItem(i);
            if (itemstack.isEmpty()) {
                return true;
            }
        }

        return false;
    }

    public static int getSlot(Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getItem(i).getItem() == item) {
                return i;
            }
        }

        return -1;
    }
}
