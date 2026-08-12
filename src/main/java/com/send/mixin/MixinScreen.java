package com.send.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.modules.ChestStealer;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {Screen.class},
        priority = 1
)
public abstract class MixinScreen {
    @Inject(
            method = {"renderBackground"},
            at = {@At("HEAD")},
            cancellable = true
    )
    public void render(GuiGraphics p_283688_, CallbackInfo ci) {
        ChestStealer cheststealer = MinecraftInstance.XPowerClient.moduleManager.getModule(ChestStealer.class);

        try {
            if (cheststealer.getState()
                    && cheststealer.SilentValue.get()
                    && MinecraftInstance.mc.screen instanceof AbstractContainerScreen<?> abstractcontainerscreen
                    && abstractcontainerscreen.getMenu() instanceof ChestMenu) {
                ci.cancel();
            }
        } catch (NullPointerException nullpointerexception) {
        }
    }
}
