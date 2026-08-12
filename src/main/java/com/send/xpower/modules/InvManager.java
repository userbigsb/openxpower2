package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.MoveUtils;
import com.send.xpower.utils.OldNaming;
import com.send.xpower.utils.block.BlockUtils;
import com.send.xpower.utils.item.InventoryUtils;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class InvManager extends Module {
    public final IntValue slotWeapon = new IntValue("Weapon Slot", 1, 1, 9);
    public final IntValue slotPick = new IntValue("Pickaxe Slot", 2, 1, 9);
    public final IntValue slotAxe = new IntValue("Axe Slot", 3, 1, 9);
    public final IntValue slotGapple = new IntValue("Gapple Slot", 4, 1, 9);
    public final IntValue slotWater = new IntValue("Water Slot", 5, 1, 9);
    public final IntValue slotBow = new IntValue("Bow Slot", 6, 1, 9);
    public final IntValue slotBlock = new IntValue("Block Slot", 7, 1, 9);
    public final IntValue slotPearl = new IntValue("Pearl Slot", 8, 1, 9);
    public final String[] serverItems = new String[]{
            "选择游戏", "加入游戏", "职业选择菜单", "离开对局", "再来一局",
            "selector",
            "tracking compass",
            "(right click)",
            "tienda ",
            "perfil",
            "salir",
            "shop",
            "collectibles",
            "game",
            "profil",
            "lobby",
            "show all",
            "hub",
            "friends only",
            "cofre",
            "(click",
            "teleport",
            "play",
            "exit",
            "hide all",
            "jeux",
            "gadget",
            " (activ",
            "emote",
            "amis",
            "bountique",
            "choisir",
            "choose "
    };
    private final BoolValue InvOpen = new BoolValue("InvOpen", true);
    private final BoolValue swing = new BoolValue("Swing", true);
    private final BoolValue offHand = new BoolValue("Offhand Gapple", false);
    private final BoolValue Savethrow = new BoolValue("Throw", false);
    private final BoolValue NoMove = new BoolValue("NoMove", true);
    private final int[] bestArmorPieces = new int[6];
    private final List<Integer> trash = new ArrayList<>();
    private final int[] bestToolSlots = new int[2];
    private final List<Integer> gappleStackSlots = new ArrayList<>();
    private int bestSwordSlot;
    private int bestPearlSlot;
    private int bestBowSlot;
    private int bestWaterSlot;

    public InvManager() {
        super("InvManager", Category.Player, 66);
        this.addValue(this.InvOpen);
        this.addValue(this.swing);
        this.addValue(this.offHand);
        this.addValue(this.Savethrow);
        this.addValue(this.NoMove);
        this.addValue(this.slotWeapon);
        this.addValue(this.slotPick);
        this.addValue(this.slotAxe);
        this.addValue(this.slotGapple);
        this.addValue(this.slotWater);
        this.addValue(this.slotBow);
        this.addValue(this.slotBlock);
        this.addValue(this.slotPearl);
    }

    private boolean dropItem(List<Integer> listOfSlots) {
        if (!listOfSlots.isEmpty()) {
            int i = listOfSlots.remove(0);
            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, i, 1, ClickType.THROW, mc.player);
            if (this.swing.get()) {
                mc.player.connection.send(OldNaming.C0APacketAnimation(InteractionHand.MAIN_HAND));
            }

            return true;
        } else {
            return false;
        }
    }

    @EventTarget
    private void onMotion(MotionEvent event) {
        if (mc.player != null
                && mc.gameMode != null
                && (mc.screen instanceof InventoryScreen || !this.InvOpen.get())
                && event.getType() != EventType.POST
                && !mc.player.isSpectator()
                && (!this.NoMove.get() || !MoveUtils.isMoving())) {
            this.clear();

            for (int i = 5; i < 45; i++) {
                ItemStack itemstack = mc.player.containerMenu.getSlot(i).getItem();
                AbstractContainerMenu abstractcontainermenu = mc.player.containerMenu;
                if (!itemstack.isEmpty()) {
                    if ((itemstack.getItem() instanceof SwordItem || itemstack.getItem() instanceof TridentItem)
                            && InventoryUtils.isBestSword(abstractcontainermenu, itemstack)) {
                        this.bestSwordSlot = i;
                    } else if (itemstack.getItem() instanceof DiggerItem && InventoryUtils.isBestTool(abstractcontainermenu, itemstack)) {
                        int l = InventoryUtils.getToolType(itemstack);
                        if (l != -1 && i != this.bestToolSlots[l]) {
                            this.bestToolSlots[l] = i;
                        }
                    } else {
                        Item item = itemstack.getItem();
                        if (item instanceof ArmorItem) {
                            ArmorItem armoritem = (ArmorItem) item;
                            if (InventoryUtils.isBestArmor(abstractcontainermenu, itemstack)) {
                                EquipmentSlot equipmentslot = armoritem.getEquipmentSlot();
                                int j = equipmentslot.ordinal();
                                if (j >= 1 && j < this.bestArmorPieces.length + 2) {
                                    int k = this.bestArmorPieces[j];
                                    if (k == -1 || i != k) {
                                        this.bestArmorPieces[j] = i;
                                    }
                                }
                                continue;
                            }
                        }

                        if (!(itemstack.getItem() instanceof BowItem) || !InventoryUtils.isBestBow(abstractcontainermenu, itemstack)) {
                            if (itemstack.getItem() == Items.GOLDEN_APPLE) {
                                this.gappleStackSlots.add(i);
                            } else if (itemstack.getItem() == Items.ENDER_PEARL) {
                                this.bestPearlSlot = i;
                            } else if (itemstack.getItem() == Items.WATER_BUCKET) {
                                if (i != this.bestWaterSlot) {
                                    this.bestWaterSlot = i;
                                }
                            } else if (!this.trash.contains(i) && !this.isValidStack(itemstack)) {
                                this.trash.add(i);
                            }
                        } else if (i != this.bestBowSlot) {
                            this.bestBowSlot = i;
                        }
                    }
                }
            }

            if (!this.trash.isEmpty() || this.equipArmor(false) || this.sortItems(false)) {
                if (!this.equipArmor(true)) {
                    if (!this.dropItem(this.trash)) {
                        this.sortItems(true);
                    }
                }
            }
        }
    }

    private boolean isHealthPotion(ItemStack stack) {
        if (stack.getItem() instanceof PotionItem) {
            for (MobEffectInstance mobeffectinstance : PotionUtils.getMobEffects(stack)) {
                if (mobeffectinstance.getEffect() == MobEffects.HEAL) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean sortItems(boolean moveItems) {
        if (mc.player == null) {
            return false;
        } else {
            int i = this.slotWeapon.get() + 35;
            if (this.bestSwordSlot != -1 && this.bestSwordSlot != i) {
                if (moveItems) {
                    this.putItemInSlot(i, this.bestSwordSlot);
                    this.bestSwordSlot = i;
                }

                return true;
            } else {
                int j = this.slotBow.get() + 35;
                if (this.bestBowSlot != -1 && this.bestBowSlot != j) {
                    if (moveItems) {
                        this.putItemInSlot(j, this.bestBowSlot);
                        this.bestBowSlot = j;
                    }

                    return true;
                } else {
                    int k = this.slotWater.get() + 35;
                    if (this.bestWaterSlot != -1 && this.bestWaterSlot != k) {
                        if (moveItems) {
                            this.putItemInSlot(k, this.bestWaterSlot);
                            this.bestWaterSlot = k;
                        }

                        return true;
                    } else {
                        int l = this.slotGapple.get() + 35;
                        if (this.offHand.get()) {
                            if (!this.gappleStackSlots.isEmpty()) {
                                this.gappleStackSlots.sort((slot1, slot2) -> {
                                    int i3 = mc.player.containerMenu.getSlot(slot1).getItem().getCount();
                                    int j3 = mc.player.containerMenu.getSlot(slot2).getItem().getCount();
                                    return Integer.compare(i3, j3);
                                });
                                int i1 = this.gappleStackSlots.get(0);
                                if (i1 != 45) {
                                    if (moveItems) {
                                        this.putItemInSlot(45, i1);
                                        this.gappleStackSlots.set(0, 45);
                                    }

                                    return true;
                                }
                            }
                        } else if (!this.gappleStackSlots.isEmpty()) {
                            this.gappleStackSlots.sort((slot1, slot2) -> {
                                int i3 = mc.player.containerMenu.getSlot(slot1).getItem().getCount();
                                int j3 = mc.player.containerMenu.getSlot(slot2).getItem().getCount();
                                return Integer.compare(i3, j3);
                            });
                            int i2 = this.gappleStackSlots.get(0);
                            if (i2 != l) {
                                if (moveItems) {
                                    this.putItemInSlot(l, i2);
                                    this.gappleStackSlots.set(0, l);
                                }

                                return true;
                            }
                        }

                        int[] aint = new int[]{this.slotPick.get() + 35, this.slotAxe.get() + 35};

                        for (int j1 : this.bestToolSlots) {
                            if (j1 != -1) {
                                int k1 = InventoryUtils.getToolType(mc.player.containerMenu.getSlot(j1).getItem());
                                if (k1 != -1 && j1 != aint[k1]) {
                                    if (moveItems) {
                                        int l1 = aint[k1];
                                        mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, this.bestToolSlots[k1], l1 - 36, ClickType.SWAP, mc.player);
                                        this.bestToolSlots[k1] = l1;
                                    }

                                    return true;
                                }
                            }
                        }

                        int j2 = this.slotBlock.get() + 35;
                        int k2 = this.getMostBlocks();
                        if (k2 != -1 && k2 != j2) {
                            Slot slot = mc.player.containerMenu.getSlot(j2);
                            ItemStack itemstack = slot.getItem();
                            if (itemstack.isEmpty()
                                    || !(itemstack.getItem() instanceof BlockItem)
                                    || itemstack.getCount() < mc.player.containerMenu.getSlot(k2).getItem().getCount()) {
                                this.putItemInSlot(j2, k2);
                            }
                        }

                        int l2 = this.slotPearl.get() + 35;
                        if (this.bestPearlSlot != -1 && this.bestPearlSlot != l2) {
                            if (moveItems) {
                                this.putItemInSlot(l2, this.bestPearlSlot);
                                this.bestPearlSlot = l2;
                            }

                            return true;
                        } else {
                            return false;
                        }
                    }
                }
            }
        }
    }

    public int getMostBlocks() {
        int i = 0;
        int j = -1;

        for (int k = 9; k < 45; k++) {
            Slot slot = mc.player.containerMenu.getSlot(k);
            ItemStack itemstack = slot.getItem();
            if (!itemstack.isEmpty() && itemstack.getItem() instanceof BlockItem && itemstack.getCount() > i) {
                boolean flag = true;
                String s = itemstack.getItem().getName(itemstack).getString().toLowerCase();

                for (String s1 : this.serverItems) {
                    if (s.contains(s1.toLowerCase())) {
                        flag = false;
                        break;
                    }
                }

                if (flag) {
                    i = itemstack.getCount();
                    j = k;
                }
            }
        }

        return j;
    }

    private boolean equipArmor(boolean moveItems) {
        for (int i = 0; i < this.bestArmorPieces.length; i++) {
            int j = this.bestArmorPieces[i];
            if (j != -1) {
                int k = this.getArmorSlot(EquipmentSlot.values()[i]);
                if (k >= 0 && k < mc.player.containerMenu.slots.size()) {
                    ItemStack itemstack = mc.player.containerMenu.getSlot(k).getItem();
                    if (itemstack.isEmpty()) {
                        if (moveItems) {
                            mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, j, 0, ClickType.QUICK_MOVE, mc.player);
                        }

                        return true;
                    }
                }
            }
        }

        return false;
    }

    private int getArmorSlot(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> 5;
            case CHEST -> 6;
            case LEGS -> 7;
            case FEET -> 8;
            default -> -1;
        };
    }

    private void putItemInSlot(int slot, int slotIn) {
        mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, slotIn, slot == 45 ? 40 : slot - 36, ClickType.SWAP, mc.player);
    }

    private boolean isValidStack(ItemStack stack) {
        Item item = stack.getItem();
        if (item != Items.TOTEM_OF_UNDYING
                && item != Items.SLIME_BALL
                && item != Items.END_CRYSTAL
                && item != Items.FIRE_CHARGE
                && item != Items.TNT
                && item != Items.ARROW
                && item != Items.ELYTRA
                && (item != Items.SNOWBALL && item != Items.EGG || !this.Savethrow.get())) {
            if (item instanceof BlockItem && BlockUtils.isValidBlock(((BlockItem) item).getBlock())) {
                return true;
            } else {
                return item instanceof PotionItem ? true : item.getFoodProperties() != null;
            }
        } else {
            return true;
        }
    }

    @Override
    public void onDisabler() {
        this.clear();
    }

    private void clear() {
        this.trash.clear();
        this.bestBowSlot = -1;
        this.bestSwordSlot = -1;
        this.bestWaterSlot = -1;
        this.gappleStackSlots.clear();
        Arrays.fill(this.bestArmorPieces, -1);
        Arrays.fill(this.bestToolSlots, -1);
    }
}
