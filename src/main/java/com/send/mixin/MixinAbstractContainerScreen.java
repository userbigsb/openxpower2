package com.send.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.modules.Animations;
import com.send.xpower.modules.ChestStealer;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {AbstractContainerScreen.class},
        priority = 1
)
public abstract class MixinAbstractContainerScreen extends Screen {
    private final long lastMS = System.currentTimeMillis();
    private float progress = 0.0F;

    protected MixinAbstractContainerScreen(Component title) {
        super(title);
    }

    @Inject(
            method = {"render"},
            at = {@At("HEAD")},
            cancellable = true
    )
    protected void renderHead(GuiGraphics p_283479_, int p_283661_, int p_281248_, float p_281886_, CallbackInfo ci) {
        int i = this.width;
        int j = this.height;
        ChestStealer cheststealer = MinecraftInstance.XPowerClient.moduleManager.getModule(ChestStealer.class);

        try {
            if (cheststealer.getState()
                    && cheststealer.SilentValue.get()
                    && MinecraftInstance.mc.screen instanceof AbstractContainerScreen<?> abstractcontainerscreen
                    && abstractcontainerscreen.getMenu() instanceof ChestMenu) {
                String s1 = "Stealing...";
                p_283479_.drawString(MinecraftInstance.mc.font, s1, (float) (i - MinecraftInstance.mc.font.width(s1)) / 2.0F, (float) j / 2.0F + 30.0F, -1,false);
                ci.cancel();
            } else {
                if (this.progress >= 1.0F) {
                    this.progress = 1.0F;
                } else {
                    this.progress = (float) (System.currentTimeMillis() - this.lastMS) / 300.0F;
                }

                double d0 = 1.0 - Math.pow((double) (1.0F - this.progress), 4.0);
                String s = MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class).GuiAnimation.get();
                switch (s) {
                    case "Zoom":
                        p_283479_.pose().translate((1.0 - d0) * (double) ((float) i / 2.0F), (1.0 - d0) * (double) ((float) j / 2.0F), 0.0);
                        p_283479_.pose().scale((float) d0, (float) d0, 1.0F);
                        break;
                    case "HSlide":
                        p_283479_.pose().translate((1.0 - d0) * (double) (-i), 0.0, 0.0);
                        break;
                    case "VSlide":
                        p_283479_.pose().translate(0.0, (1.0 - d0) * (double) (-j), 0.0);
                        break;
                    case "HVSlide":
                        p_283479_.pose().translate((1.0 - d0) * (double) (-i), (1.0 - d0) * (double) (-j), 0.0);
                }
            }
        } catch (NullPointerException nullpointerexception) {
        }
    }
}
