package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.Event;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.utils.MoveUtils;
import com.send.xpower.utils.OldNaming;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.Blocks;

public class NoSlow extends Module {
    public final FloatValue leftImpulse = new FloatValue("leftImpulse", 1.0F, 0.2F, 1.0F);
    public final FloatValue forwardImpulse = new FloatValue("forwardImpulse", 1.0F, 0.2F, 1.0F);
    public final IntValue BJDDelay = new IntValue("BJDDelay", 3, 0, 5);
    private final ListValue ModeValue = new ListValue("Mode", new String[]{"Heypixel", "Hyt", "None"}, "Heypixel");
    private final BoolValue UseC09 = new BoolValue("UseC09", true);
    private float delay;
    private boolean noslow;

    public NoSlow() {
        super("NoSlow", Category.Player);
        this.addValue(this.ModeValue);
        this.addValue(this.UseC09);
        this.addValue(this.leftImpulse);
        this.addValue(this.forwardImpulse);
        this.addValue(this.BJDDelay);
    }

    @EventTarget
    private void onMotion(MotionEvent event) {
        if (mc.player != null && mc.player.isUsingItem() && !XPowerClient.moduleManager.getModule(Stuck.class).getState()) {
            int i = mc.player.getInventory().selected;
            String s = this.ModeValue.get().toLowerCase();
            switch (s) {
                case "heypixel":
                    if (this.noslow) {
                        if (mc.player.getUsedItemHand() == InteractionHand.OFF_HAND) {
                            if (event.getType() == EventType.PRE) {
                                if (mc.player.getItemInHand(InteractionHand.OFF_HAND).getUseAnimation() == UseAnim.EAT) {
                                    if (this.UseC09.get()) {
                                        mc.player.connection.send(OldNaming.C09PacketHeldItemChange(i % 8 + 1));
                                        mc.player.connection.send(OldNaming.C09PacketHeldItemChange(i % 7 + 2));
                                        mc.player.connection.send(OldNaming.C09PacketHeldItemChange(i));
                                    } else {
                                        Int2ObjectMap<ItemStack> int2objectmap = new Int2ObjectOpenHashMap();
                                        int2objectmap.put(36, new ItemStack(Items.BARRIER));
                                        mc.player
                                                .connection
                                                .send(OldNaming.C0EPacketClickWindow(0, 0, 36, 0, ClickType.SWAP, new ItemStack(Blocks.BARRIER), int2objectmap));
                                    }
                                } else if (this.UseC09.get()) {
                                    mc.player.connection.send(OldNaming.C09PacketHeldItemChange(i % 8 + 1));
                                    mc.player.connection.send(OldNaming.C09PacketHeldItemChange(i % 7 + 2));
                                    mc.player.connection.send(OldNaming.C09PacketHeldItemChange(i));
                                } else {
                                    Int2ObjectMap<ItemStack> int2objectmap1 = new Int2ObjectOpenHashMap();
                                    int2objectmap1.put(36, new ItemStack(Items.BARRIER));
                                    mc.player
                                            .connection
                                            .send(OldNaming.C0EPacketClickWindow(0, 0, 36, 0, ClickType.SWAP, new ItemStack(Blocks.BARRIER), int2objectmap1));
                                }
                            }
                        } else if (event.getType() == EventType.PRE) {
                            Int2ObjectMap<ItemStack> int2objectmap2 = new Int2ObjectOpenHashMap();
                            int2objectmap2.put(36, new ItemStack(Items.BARRIER));
                            mc.player
                                    .connection
                                    .send(OldNaming.C0EPacketClickWindow(0, 0, 36, 0, ClickType.SWAP, new ItemStack(Blocks.BARRIER), int2objectmap2));
                        }
                    }
                    break;
                case "hyt":
                    if (!MoveUtils.isMoving()) {
                        return;
                    }

                    ItemStack itemstack = mc.player.getMainHandItem();
                    boolean flag = itemstack.getItem() == Items.DIAMOND_SWORD
                            || itemstack.getItem() == Items.IRON_SWORD
                            || itemstack.getItem() == Items.GOLDEN_SWORD
                            || itemstack.getItem() == Items.STONE_SWORD
                            || itemstack.getItem() == Items.WOODEN_SWORD;
                    if (flag) {
                        if (event.getType() == EventType.PRE) {
                            mc.player.connection.send(OldNaming.C09PacketHeldItemChange((i + 1) % 9));
                            mc.player.connection.send(OldNaming.C0FPacketConfirmTransaction(32767));
                            mc.player.connection.send(OldNaming.C09PacketHeldItemChange(i));
                        }

                        if (event.getType() == EventType.POST) {
                            mc.player.connection.send(OldNaming.C08PacketPlayerUseItem(InteractionHand.MAIN_HAND));
                        }
                    }
            }
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (mc.player != null) {
            String s = this.ModeValue.get().toLowerCase();
            switch (s) {
                case "heypixel":
                    if (!mc.player.isUsingItem()
                            || mc.player.getItemInHand(mc.player.getUsedItemHand()).getUseAnimation() != UseAnim.EAT
                            && mc.player.getItemInHand(mc.player.getUsedItemHand()).getUseAnimation() != UseAnim.DRINK) {
                        if (!mc.player.isUsingItem()
                                || mc.player.getItemInHand(InteractionHand.OFF_HAND).getUseAnimation() != UseAnim.BOW
                                && mc.player.getItemInHand(InteractionHand.OFF_HAND).getUseAnimation() != UseAnim.CROSSBOW) {
                            this.delay = 0.0F;
                        } else {
                            this.delay++;
                        }
                    } else {
                        this.delay++;
                    }

                    this.noslow = true;
                    if (this.delay >= (float) this.BJDDelay.get()) {
                        this.leftImpulse.set(1.0F);
                        this.forwardImpulse.set(1.0F);
                    } else {
                        this.leftImpulse.set(0.2F);
                        this.forwardImpulse.set(0.2F);
                    }
                    break;
                case "hyt":
                    ItemStack itemstack = mc.player.getMainHandItem();
                    boolean flag = itemstack.getItem() == Items.DIAMOND_SWORD
                            || itemstack.getItem() == Items.IRON_SWORD
                            || itemstack.getItem() == Items.GOLDEN_SWORD
                            || itemstack.getItem() == Items.STONE_SWORD
                            || itemstack.getItem() == Items.WOODEN_SWORD;
                    if (flag) {
                        if (mc.player.getOffhandItem().isEmpty()) {
                            mc.player.setItemInHand(InteractionHand.OFF_HAND, Items.SHIELD.getDefaultInstance());
                        }

                        this.leftImpulse.set(1.0F);
                        this.forwardImpulse.set(1.0F);
                    } else {
                        this.leftImpulse.set(0.2F);
                        this.forwardImpulse.set(0.2F);
                    }
            }
        }
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (this.ModeValue.get().equalsIgnoreCase("heypixel") && packet instanceof ServerboundUseItemPacket) {
            this.delay = 0.0F;
        }
    }
}
