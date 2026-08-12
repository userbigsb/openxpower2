package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.AttackEvent;
import com.send.xpower.events.ClickBlockEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.utils.item.FakeItemRender;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;

public class AutoTool extends Module {
    public final BoolValue autoWeapon = new BoolValue("AutoWeapon", false);
    public final BoolValue FakeItemValue = new BoolValue("FakeItem", true);
    public final BoolValue switchBack = new BoolValue("SwitchBack", true);
    public final BoolValue onlySneaking = new BoolValue("OnlySneaking", false);
    private int formerSlot = -1;

    public AutoTool() {
        super("AutoTool", Category.Player);
        this.addValue(this.autoWeapon);
        this.addValue(this.FakeItemValue);
        this.addValue(this.switchBack);
        this.addValue(this.onlySneaking);
        this.setState(true);
    }

    @EventTarget
    private void onClickBlock(ClickBlockEvent event) {
        if (mc.player != null && mc.level != null && (!this.onlySneaking.get() || mc.player.isCrouching())) {
            int i = this.getBestToolSlot(mc.level.getBlockState(event.getPos()));
            if (i != -1 && mc.player.getInventory().selected != i) {
                if (this.FakeItemValue.get() && FakeItemRender.fakeItem == -1) {
                    FakeItemRender.fakeItem = mc.player.getInventory().selected;
                }

                if (this.formerSlot == -1) {
                    this.formerSlot = mc.player.getInventory().selected;
                }

                mc.player.getInventory().selected = i;
            }
        }
    }

    @EventTarget
    private void onAttack(AttackEvent event) {
        if (event.getTarget() instanceof LivingEntity && this.autoWeapon.get()) {
            int i = this.getBestWeaponSlot();
            if (i != -1) {
                if (this.formerSlot == -1) {
                    this.formerSlot = mc.player.getInventory().selected;
                }

                mc.player.getInventory().selected = i;
            }
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (!mc.options.keyAttack.isDown() || XPowerClient.moduleManager.getModule(BedBreaker.class).pos != null) {
            if (this.switchBack.get() && this.formerSlot != -1) {
                mc.player.getInventory().selected = this.formerSlot;
                this.formerSlot = -1;
            }

            FakeItemRender.fakeItem = -1;
        }
    }

    private int getBestToolSlot(BlockState state) {
        int i = -1;
        float f = 1.0F;

        for (int j = 0; j < 9; j++) {
            ItemStack itemstack = mc.player.getInventory().getItem(j);
            float f1 = itemstack.getDestroySpeed(state);
            if ((!(itemstack.getItem() instanceof AxeItem) || EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SHARPNESS, itemstack) < 10) && f1 > f) {
                f = f1;
                i = j;
            }
        }

        return i;
    }

    private int getBestWeaponSlot() {
        int i = -1;
        float f = 0.0F;

        for (int j = 0; j < 9; j++) {
            ItemStack itemstack = mc.player.getInventory().getItem(j);
            if (itemstack.getItem() instanceof SwordItem || itemstack.getItem() instanceof TridentItem) {
                float f1 = this.getItemDamage(itemstack);
                if (f1 > f) {
                    f = f1;
                    i = j;
                }
            }
        }

        return i;
    }

    private float getItemDamage(ItemStack stack) {
        float f = 0.0F;
        if (stack.getItem() instanceof TieredItem) {
            Tier tier = ((TieredItem) stack.getItem()).getTier();
            f = tier.getAttackDamageBonus();
        }

        return f + (float) EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SHARPNESS, stack) * 1.25F;
    }
}
