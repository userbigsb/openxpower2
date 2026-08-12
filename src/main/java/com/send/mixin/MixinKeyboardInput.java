package com.send.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.send.xpower.XPowerClient;
import com.send.xpower.events.MoveInputEvent;
import com.send.xpower.modules.GuiMove;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {KeyboardInput.class},
        priority = 1
)
public class MixinKeyboardInput extends Input {
    @Shadow
    @Final
    private Options options;

    @Redirect(
            method = {"tick"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/KeyMapping;isDown()Z"
            )
    )
    private boolean hookInventoryMove(KeyMapping keyMapping) {
        return MinecraftInstance.XPowerClient.moduleManager.getModule(GuiMove.class).shouldHandleInputs()
                ? this.getPressedOnKeyboard(keyMapping)
                : keyMapping.isDown();
    }

    @Inject(
            method = {"tick"},
            at = {@At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/player/KeyboardInput;down:Z",
                    ordinal = 0
            )}
    )
    private void hookInventoryMoveSprint(boolean p_234118_, float p_234119_, CallbackInfo ci) {
        if (MinecraftInstance.XPowerClient.moduleManager.getModule(GuiMove.class).shouldHandleInputs()) {
            this.getPressedOnKeyboard(MinecraftInstance.mc.options.keySprint);
        }
    }

    @Inject(
            at = {@At("TAIL")},
            method = {"tick"}
    )
    private void onTickTail(boolean pIsMovingSlowly, float p_234119_, CallbackInfo ci) {
        this.forwardImpulse = this.up == this.down ? 0.0F : (this.up ? 1.0F : -1.0F);
        this.leftImpulse = this.left == this.right ? 0.0F : (this.left ? 1.0F : -1.0F);
        MoveInputEvent eventMoveInput = new MoveInputEvent(this.forwardImpulse, this.leftImpulse, this.jumping, this.shiftKeyDown, 0.3);
        XPowerClient.Instance.eventManager.callEvent(eventMoveInput);
        double sneakMultiplier = eventMoveInput.getSneakSlowDownMultiplier();
        this.forwardImpulse = eventMoveInput.getForward();
        this.leftImpulse = eventMoveInput.getStrafe();
        this.jumping = eventMoveInput.isJump();
        this.shiftKeyDown = eventMoveInput.isSneak();
        if (pIsMovingSlowly) {
            this.leftImpulse = (float)((double)this.leftImpulse * sneakMultiplier);
            this.forwardImpulse = (float)((double)this.forwardImpulse * sneakMultiplier);
        }
    }



    private boolean getPressedOnKeyboard(KeyMapping keyBinding) {
        return (keyBinding != MinecraftInstance.mc.options.keyShift
                || !MinecraftInstance.XPowerClient.moduleManager.getModule(GuiMove.class).noShift.get()
                || MinecraftInstance.mc.screen == null) && (InputConstants.isKeyDown(MinecraftInstance.mc.getWindow().getWindow(), keyBinding.getKey().getValue()) || keyBinding.isDown());
    }
}
