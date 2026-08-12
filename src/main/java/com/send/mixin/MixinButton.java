package com.send.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.send.xpower.modules.HUD;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

@Mixin(
        value = {AbstractButton.class},
        priority = 1
)
public class MixinButton {
    @Unique
    private float openxpower$cut = 0.0F;
    @Unique
    private float openxpower$alpha = 120.0F;

    @Inject(
            method = {"renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"},
            at = {@At("HEAD")},
            cancellable = true
    )
    public void onRenderButton(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        // ✅ 改成 AbstractButton
        AbstractButton button = (AbstractButton) (Object) this;
        int i = button.getX();
        int j = button.getY();
        int k = button.getWidth();
        int l = button.getHeight();
        boolean flag = mouseX >= i && mouseY >= j && mouseX < i + k && mouseY < j + l;
        if (button.active && flag) {
            this.openxpower$cut = Math.min(this.openxpower$cut + 0.05F * partialTick, 4.0F);
            this.openxpower$alpha = Math.min(this.openxpower$alpha + 0.3F * partialTick, 210.0F);
        } else {
            this.openxpower$cut = Math.max(this.openxpower$cut - 0.05F * partialTick, 0.0F);
            this.openxpower$alpha = Math.max(this.openxpower$alpha - 0.3F * partialTick, 120.0F);
        }

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        String s = HUD.ButtonValue.get().toLowerCase();
        switch (s) {
            case "xpower":
                int k1 = new Color(0.2F, 0.2F, 0.2F, this.openxpower$alpha / 255.0F).getRGB();
                guiGraphics.fill(i + (int) this.openxpower$cut, j, i + k - (int) this.openxpower$cut, j + l, k1);
                int j1 = Color.BLACK.getRGB();
                guiGraphics.fill(i, j, i + k, j + 1, j1);
                guiGraphics.fill(i, j + l - 1, i + k, j + l, j1);
                guiGraphics.fill(i, j, i + 1, j + l, j1);
                guiGraphics.fill(i + k - 1, j, i + k, j + l, j1);
                guiGraphics.drawString(
                        MinecraftInstance.mc.font,
                        button.getMessage().getString(),
                        i + k / 2 - MinecraftInstance.mc.font.width(button.getMessage()) / 2,
                        j + (l - 8) / 2,
                        Color.WHITE.getRGB(),
                        true
                );
                ci.cancel();
                break;
            case "liquidbounce":
                int i1 = button.active ? new Color(0.0F, 0.0F, 0.0F, this.openxpower$alpha / 255.0F).getRGB() : new Color(0.5F, 0.5F, 0.5F, 0.5F).getRGB();
                guiGraphics.fill(i + (int) this.openxpower$cut, j, i + k - (int) this.openxpower$cut, j + l, i1);
                guiGraphics.drawString(
                        MinecraftInstance.mc.font,
                        button.getMessage().getString(),
                        i + k / 2 - MinecraftInstance.mc.font.width(button.getMessage()) / 2,
                        j + (l - 8) / 2,
                        Color.WHITE.getRGB(),
                        true
                );
                ci.cancel();
        }
    }
}