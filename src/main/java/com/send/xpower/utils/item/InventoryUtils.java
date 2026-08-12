package com.send.xpower.utils.item;

import com.google.common.collect.Multimap;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;

import java.util.Iterator;

public final class InventoryUtils extends MinecraftInstance {
    public static boolean isBestBow(AbstractContainerMenu handler, ItemStack itemStack) {
        double d0 = -1.0;
        ItemStack itemstack = ItemStack.EMPTY;

        for (int i = 9; i < 45; i++) {
            ItemStack itemstack1 = handler.getSlot(i).getItem();
            if (!itemstack1.isEmpty() && itemstack1.getItem() instanceof BowItem) {
                double d1 = getBowDamage(itemstack1);
                if (d1 > d0) {
                    itemstack = itemstack1;
                    d0 = d1;
                }
            }
        }

        return itemStack.equals(itemstack) || getBowDamage(itemStack) > d0;
    }

    public static double getBowDamage(ItemStack stack) {
        double d0 = 0.0;
        if (stack.getItem() instanceof BowItem && stack.hasFoil()) {
            d0 += (double) getLevel(Enchantments.POWER_ARROWS, stack);
        }

        return d0;
    }

    public static boolean isBestTool(AbstractContainerMenu handler, ItemStack itemStack) {
        int i = getToolType(itemStack);
        Tool inventoryutils$tool = new Tool(-1, -1.0, ItemStack.EMPTY);

        for (int j = 9; j < 45; j++) {
            ItemStack itemstack = handler.getSlot(j).getItem();
            if (!itemstack.isEmpty() && itemstack.getItem() instanceof DiggerItem && i == getToolType(itemstack)) {
                double d0 = (double) getToolScore(itemstack);
                if (d0 > (double) getToolScore(inventoryutils$tool.getItem())) {
                    inventoryutils$tool = new Tool(j, d0, itemstack);
                }
            }
        }

        return inventoryutils$tool.getItem().equals(itemStack) || getToolScore(itemStack) > getToolScore(inventoryutils$tool.getItem());
    }

    public static float getToolScore(ItemStack stack) {
        float f = 0.0F;
        Item item = stack.getItem();
        if (item instanceof DiggerItem diggeritem) {
            if (item instanceof PickaxeItem) {
                f = diggeritem.getDestroySpeed(stack, Blocks.STONE.defaultBlockState()) - 0.0F;
            } else {
                if (!(item instanceof AxeItem)) {
                    return 1.0F;
                }

                f = diggeritem.getDestroySpeed(stack, Blocks.DARK_OAK_LOG.defaultBlockState());
            }

            f += (float) getLevel(Enchantments.BLOCK_EFFICIENCY, stack) * 0.0075F;
            f += (float) getLevel(Enchantments.BLOCK_EFFICIENCY, stack) / 100.0F;
            f += (float) getLevel(Enchantments.SHARPNESS, stack);
        }

        return f;
    }

    public static boolean isBestSword(AbstractContainerMenu c, ItemStack itemStack) {
        double d0 = 0.0;
        ItemStack itemstack = ItemStack.EMPTY;

        for (int i = 9; i < 45; i++) {
            ItemStack itemstack1 = c.getSlot(i).getItem();
            if (!itemstack1.isEmpty() && (itemstack1.getItem() instanceof SwordItem || itemstack1.getItem() instanceof TridentItem)) {
                double d1 = getItemDamage(itemstack1);
                if (d1 > d0) {
                    d0 = d1;
                    itemstack = itemstack1;
                }
            }
        }

        return itemstack.equals(itemStack) || getItemDamage(itemStack) > d0;
    }

    public static boolean isBestArmor(AbstractContainerMenu c, ItemStack itemStack) {
        ArmorItem armoritem = (ArmorItem) itemStack.getItem();
        double d0 = 0.0;
        ItemStack itemstack = ItemStack.EMPTY;

        for (int i = 5; i < 45; i++) {
            ItemStack itemstack1 = c.getSlot(i).getItem();
            if (!itemstack1.isEmpty()) {
                Item item = itemstack1.getItem();
                if (item instanceof ArmorItem) {
                    ArmorItem armoritem1 = (ArmorItem) item;
                    if (armoritem1.getEquipmentSlot().getFilterFlag() - 1 == armoritem.getEquipmentSlot().getFilterFlag() - 1) {
                        double d1 = getDamageReduction(itemstack1);
                        if (d1 > d0) {
                            d0 = d1;
                            itemstack = itemstack1;
                        }
                    }
                }
            }
        }

        return itemstack.equals(itemStack) || getDamageReduction(itemStack) > d0;
    }

    public static double getDamageReduction(ItemStack stack) {
        double d0 = 0.0;
        if (stack.getItem() instanceof ArmorItem armoritem) {
            d0 += (double) armoritem.getDefense();
            if (stack.hasFoil()) {
                d0 += (double) getLevel(Enchantments.ALL_DAMAGE_PROTECTION, stack) * 0.25;
            }

            return d0;
        } else {
            return 0.0;
        }
    }

    public static double getItemDamage(ItemStack stack) {
        double d0 = 0.0;
        Multimap<Attribute, AttributeModifier> multimap = stack.getAttributeModifiers(EquipmentSlot.MAINHAND);

        for (Attribute attribute : multimap.keySet()) {
            if (attribute.getDescriptionId().equals("attribute.name.generic.attack_damage")) {
                Iterator<AttributeModifier> iterator = multimap.get(attribute).iterator();
                if (iterator.hasNext()) {
                    d0 += iterator.next().getAmount();
                }
                break;
            }
        }

        if (stack.hasFoil()) {
            d0 += (double) EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, stack);
            d0 += (double) EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SHARPNESS, stack) * 1.25;
        }

        return d0;
    }

    private static int getLevel(Enchantment registryKey, ItemStack itemStack) {
        return EnchantmentHelper.getItemEnchantmentLevel(registryKey, itemStack);
    }

    public static int getToolType(ItemStack stack) {
        DiggerItem diggeritem = (DiggerItem) stack.getItem();
        if (diggeritem instanceof PickaxeItem) {
            return 0;
        } else {
            return diggeritem instanceof AxeItem ? 1 : -1;
        }
    }

    private static record Tool(int slot, double efficiency, ItemStack stack) {
        public ItemStack getItem() {
            return this.stack;
        }
    }
}
