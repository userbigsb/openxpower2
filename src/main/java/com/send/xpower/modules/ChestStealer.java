package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.event.EventType;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.MoveUtils;
import com.send.xpower.utils.RandomUtils;
import com.send.xpower.utils.item.InventoryUtils;
import com.send.xpower.utils.timer.MSTimer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;

public class ChestStealer extends Module {
    public final BoolValue NoMove = new BoolValue("NoMove", true);
    public final BoolValue SilentValue = new BoolValue("Silent", true);
    public final BoolValue PickTrash = new BoolValue("PickTrash", true);
    public final BoolValue StealFromOtherContainers = new BoolValue("StealFromOtherContainers", true);
    private final IntValue MinDelay = new IntValue("MinDelay", 50, 0, 600);
    private final IntValue MaxDelay = new IntValue("MaxDelay", 75, 0, 600);
    private final MSTimer timer = new MSTimer();
    private float nextClickDelay = 0.0F;

    public ChestStealer() {
        super("ChestStealer", Category.Player, 66);
        this.addValue(this.MinDelay);
        this.addValue(this.MaxDelay);
        this.addValue(this.NoMove);
        this.addValue(this.SilentValue);
        this.addValue(this.PickTrash);
        this.addValue(this.StealFromOtherContainers);
    }

    @Override
    public String getTag() {
        return "Delay: " + this.MinDelay.get() + " " + this.MaxDelay.get();
    }

    @EventTarget
    private void onMotion(MotionEvent event) {
        if (event.getType() != EventType.POST && mc.player != null && mc.gameMode != null && (!this.NoMove.get() || !MoveUtils.isMoving())) {
            if (mc.screen instanceof AbstractContainerScreen<?> abstractcontainerscreen) {
                if (mc.screen instanceof InventoryScreen || !this.timer.hasTimePassed((long) this.nextClickDelay)) {
                    return;
                }

                if (abstractcontainerscreen.getMenu() instanceof ChestMenu
                        || this.StealFromOtherContainers.get()
                        && (abstractcontainerscreen.getMenu() instanceof FurnaceMenu || abstractcontainerscreen.getMenu() instanceof BrewingStandMenu)) {
                    for (int i = 0;
                         i
                                 < (
                                 abstractcontainerscreen.getMenu() instanceof ChestMenu
                                         ? ((ChestMenu) abstractcontainerscreen.getMenu()).getRowCount() * 9
                                         : abstractcontainerscreen.getMenu().slots.size()
                         );
                         i++
                    ) {
                        ItemStack itemstack = abstractcontainerscreen.getMenu().getSlot(i).getItem();
                        if (!itemstack.isEmpty() && (this.isItemUseful(abstractcontainerscreen.getMenu(), itemstack) || this.PickTrash.get())) {
                            mc.gameMode.handleInventoryMouseClick(abstractcontainerscreen.getMenu().containerId, i, 0, ClickType.QUICK_MOVE, mc.player);
                            this.timer.reset();
                            this.nextClickDelay = RandomUtils.nextFloat((float) this.MinDelay.get(), (float) this.MaxDelay.get());
                            return;
                        }
                    }

                    mc.player.closeContainer();
                }
            }
        }
    }

    private boolean isItemUseful(AbstractContainerMenu containerMenu, ItemStack itemStack) {
        Item item = itemStack.getItem();
        return item == Items.TOTEM_OF_UNDYING
                || item == Items.SLIME_BALL
                || item == Items.END_CRYSTAL
                || item == Items.FIRE_CHARGE
                || item == Items.TNT
                || item == Items.ARROW
                || item == Items.ENDER_PEARL
                || item == Items.SNOWBALL
                || item == Items.EGG
                || item instanceof AxeItem
                || item instanceof PickaxeItem
                || item instanceof BowItem
                || item instanceof CrossbowItem
                || item instanceof PotionItem
                || item instanceof BlockItem
                || item == Items.WATER_BUCKET
                || itemStack.getItem().getFoodProperties() != null
                || (item instanceof SwordItem || item instanceof TridentItem) && InventoryUtils.isBestSword(containerMenu, itemStack)
                || item instanceof ArmorItem && InventoryUtils.isBestArmor(containerMenu, itemStack);
    }
}
