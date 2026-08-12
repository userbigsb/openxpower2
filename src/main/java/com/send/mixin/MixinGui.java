package com.send.mixin;

import com.send.xpower.modules.HUD;
import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.item.FakeItemRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(
        value = {Gui.class},
        priority = 1
)
public abstract class MixinGui {
    @Shadow
    protected int overlayMessageTime;
    @Shadow
    @Nullable
    protected Component subtitle;
    @Shadow
    protected int titleTime;
    @Shadow
    @Nullable
    protected Component title;
    @Shadow
    protected int tickCount;
    @Shadow
    @Final
    protected Minecraft minecraft;
    @Shadow
    protected int toolHighlightTimer;
    @Shadow
    protected ItemStack lastToolHighlight;

    @Shadow
    protected abstract void updateVignetteBrightness(Entity var1);

    @Inject(
            method = {"renderEffects"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void onRenderEffects(CallbackInfo ci) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(HUD.class).EffectsValue.get()) {
            ci.cancel();
        }
    }

    /**
     * @author 1
     * @reason 1
     */
    @Overwrite
    private void tick() {
        if (this.overlayMessageTime > 0) {
            this.overlayMessageTime--;
        }

        if (this.titleTime > 0) {
            this.titleTime--;
            if (this.titleTime <= 0) {
                this.title = null;
                this.subtitle = null;
            }
        }

        this.tickCount++;
        Entity entity = this.minecraft.getCameraEntity();
        if (entity != null) {
            this.updateVignetteBrightness(entity);
        }

        if (this.minecraft.player != null) {
            int i = this.minecraft.player.getInventory().selected;
            if (FakeItemRender.fakeItem != -1) {
                i = FakeItemRender.fakeItem;
            }

            ItemStack itemstack = (ItemStack) this.minecraft.player.getInventory().items.get(i);
            if (itemstack.isEmpty()) {
                this.toolHighlightTimer = 0;
            } else if (this.lastToolHighlight.isEmpty()
                    || itemstack.getItem() != this.lastToolHighlight.getItem()
                    || !itemstack.getHoverName().equals(this.lastToolHighlight.getHoverName())
                    || !itemstack.getHighlightTip(itemstack.getHoverName()).equals(this.lastToolHighlight.getHighlightTip(this.lastToolHighlight.getHoverName()))) {
                this.toolHighlightTimer = 40;
            } else if (this.toolHighlightTimer > 0) {
                this.toolHighlightTimer--;
            }

            this.lastToolHighlight = itemstack;
        }
    }
}
