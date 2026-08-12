package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.OldNaming;
import com.send.xpower.utils.item.ItemUtils;
import com.send.xpower.utils.timer.MSTimer;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

public class AutoSoup extends Module {
    private final FloatValue healthValue = new FloatValue("Health", 15.0F, 0.0F, 20.0F);
    private final IntValue delayValue = new IntValue("Delay", 150, 0, 500);
    private final ListValue bowlValue = new ListValue("Bowl", new String[]{"Drop", "Move", "Stay"}, "Drop");
    private final ListValue SwitchValue = new ListValue("SwitchValue", new String[]{"Normal", "Packet"}, "Normal");
    private final MSTimer timer = new MSTimer();

    public AutoSoup() {
        super("AutoSoup", Category.Movement);
        this.addValue(this.healthValue);
        this.addValue(this.delayValue);
        this.addValue(this.bowlValue);
        this.addValue(this.SwitchValue);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        LocalPlayer localplayer = mc.player;
        if (localplayer != null) {
            int i = ItemUtils.findItem(0, 9, Items.MUSHROOM_STEW);
            if (localplayer.getHealth() <= this.healthValue.get() && i != -1 && this.timer.hasTimePassed((long) this.delayValue.get())) {
                int l = 0;
                String s = this.SwitchValue.get();
                switch (s) {
                    case "Normal":
                        l = mc.player.getInventory().selected;
                        mc.player.getInventory().selected = i;
                        break;
                    case "Packet":
                        localplayer.connection.send(OldNaming.C09PacketHeldItemChange(i));
                }

                localplayer.connection.send(OldNaming.C08PacketPlayerUseItem(InteractionHand.MAIN_HAND));
                if (this.bowlValue.get().equalsIgnoreCase("Drop")) {
                    localplayer.connection.send(OldNaming.C07PacketPlayerDigging(Action.DROP_ITEM, BlockPos.ZERO, Direction.DOWN));
                }

                s = this.SwitchValue.get();
                switch (s) {
                    case "Normal":
                        mc.player.getInventory().selected = l;
                        break;
                    case "Packet":
                        localplayer.connection.send(OldNaming.C09PacketHeldItemChange(localplayer.getInventory().selected));
                }

                this.timer.reset();
            } else {
                int j = ItemUtils.findItem(0, 9, Items.BOWL);
                if (this.bowlValue.get().equalsIgnoreCase("Move") && j != -1) {
                    if (!(mc.screen instanceof InventoryScreen)) {
                        return;
                    }

                    boolean flag = false;

                    for (int k = 9; k <= 35; k++) {
                        if (localplayer.getInventory().getItem(k).getItem() == Items.BOWL && localplayer.getInventory().getItem(k).getCount() < 64) {
                            flag = true;
                            break;
                        }
                    }

                    if (flag) {
                        mc.gameMode.handleInventoryMouseClick(0, j, 0, ClickType.QUICK_MOVE, localplayer);
                    }
                }

                int i1 = ItemUtils.findItem(9, 36, Items.MUSHROOM_STEW);
                if (i1 != -1 && ItemUtils.hasSpaceHotbar()) {
                    if (!(mc.screen instanceof InventoryScreen)) {
                        return;
                    }

                    mc.gameMode.handleInventoryMouseClick(0, i1, 0, ClickType.QUICK_MOVE, localplayer);
                }
            }
        }
    }
}
