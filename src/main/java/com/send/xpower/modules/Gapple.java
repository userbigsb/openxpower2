package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.MoveUtils;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;

import java.util.ArrayList;
import java.util.List;

public class Gapple extends Module {
    private final BoolValue InvOpen = new BoolValue("InvOpen", true);
    private final BoolValue NoGUI = new BoolValue("NoGUI", true);
    private final ListValue offHand = new ListValue("Offhand Item", new String[]{"Potion", "Apple"}, "Potion");
    private final BoolValue NoMove = new BoolValue("NoMove", true);
    private final List<Integer> healthPotions = new ArrayList<>();
    private final List<Integer> goldenApples = new ArrayList<>();

    public Gapple() {
        super("Gapple", Category.Player);
        this.addValue(this.InvOpen);
        this.addValue(this.NoGUI);
        this.addValue(this.offHand);
        this.addValue(this.NoMove);
    }

    @EventTarget
    private void onMotion(MotionEvent event) {
        if (mc.player != null
                && mc.gameMode != null
                && (mc.screen instanceof InventoryScreen || !this.InvOpen.get())
                && event.getType() != EventType.POST
                && !mc.player.isSpectator()
                && (!this.NoMove.get() || !MoveUtils.isMoving())
                && (!this.NoGUI.get() || mc.screen == null)) {
            this.healthPotions.clear();
            this.goldenApples.clear();

            for (int i = 5; i < 45; i++) {
                ItemStack itemstack = mc.player.containerMenu.getSlot(i).getItem();
                if (!itemstack.isEmpty()) {
                    if (itemstack.getItem() != Items.GOLDEN_APPLE && itemstack.getItem() != Items.ENCHANTED_GOLDEN_APPLE) {
                        if (itemstack.getItem() instanceof PotionItem) {
                            for (MobEffectInstance mobeffectinstance : PotionUtils.getMobEffects(itemstack)) {
                                if (mobeffectinstance.getEffect() == MobEffects.HEAL) {
                                    this.healthPotions.add(i);
                                }
                            }
                        }
                    } else {
                        this.goldenApples.add(i);
                    }
                }
            }

            ItemStack itemstack1 = mc.player.getOffhandItem();
            if ((
                    itemstack1.isEmpty()
                            || !(itemstack1.getItem() instanceof PotionItem)
                            || !PotionUtils.getMobEffects(itemstack1).stream().anyMatch(effectx -> effectx.getEffect() == MobEffects.HEAL)
            )
                    && (itemstack1.isEmpty() || itemstack1.getItem() != Items.GOLDEN_APPLE && itemstack1.getItem() != Items.ENCHANTED_GOLDEN_APPLE)) {
                if (this.offHand.get().equals("Potion")) {
                    if (!this.healthPotions.isEmpty()) {
                        mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, this.healthPotions.get(0), 40, ClickType.SWAP, mc.player);
                    }
                } else if (this.offHand.get().equals("Apple") && !this.goldenApples.isEmpty()) {
                    mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, this.goldenApples.get(0), 40, ClickType.SWAP, mc.player);
                }
            }
        }
    }
}
