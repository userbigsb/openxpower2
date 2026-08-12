package com.send.mixin;

import com.mojang.blaze3d.platform.Window;
import com.send.xpower.XPowerClient;
import com.send.xpower.events.RunTicksEvent;
import com.send.xpower.events.TickEvent;
import com.send.xpower.events.WorldEvent;
import com.send.xpower.events.event.EventType;
import com.send.xpower.modules.FastPlace;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.common.ForgeHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {Minecraft.class},
        priority = 1
)
public class MixinMinecraft {
    private static final Logger LOGGER = LogManager.getLogger();
    @Shadow
    private int rightClickDelay;
    @Shadow
    @Final
    private Window window;

    @Inject(
            method = {"<init>"},
            at = {@At("TAIL")}
    )
    private void onInit(CallbackInfo ci) {
        new XPowerClient().LoadClient();
    }

    @Inject(
            method = {"doWorldLoad"},
            at = {@At("HEAD")}
    )
    private void loadLevel(String p_261891_, LevelStorageSource.LevelStorageAccess p_261564_, PackRepository p_261826_, WorldStem p_261470_, boolean p_261465_, CallbackInfo ci) {
        WorldEvent worldevent = new WorldEvent();
        MinecraftInstance.XPowerClient.eventManager.callEvent(worldevent);
    }

    @Inject(
            method = {"runTick"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V",
                    ordinal = 0
            )}
    )
    private void runtick(boolean bl, CallbackInfo ci) {
        TickEvent tickevent = new TickEvent();
        MinecraftInstance.XPowerClient.eventManager.callEvent(tickevent);
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    public void updateTitle() {
        this.window.setTitle("XPowerClient" + " " + "3.0");
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    private void startUseItem() {
        FastPlace fastplace = MinecraftInstance.XPowerClient.moduleManager.getModule(FastPlace.class);
        if (!MinecraftInstance.mc.gameMode.isDestroying() || fastplace.DestroyingReTurn.get()) {
            if (fastplace.getState()) {
                if (fastplace.onlyBlock.get()) {
                    if (!(MinecraftInstance.mc.player.getMainHandItem().getItem() instanceof BlockItem)
                            && !(MinecraftInstance.mc.player.getOffhandItem().getItem() instanceof BlockItem)) {
                        this.rightClickDelay = 4;
                    } else {
                        this.rightClickDelay = fastplace.delay.get();
                    }
                } else {
                    this.rightClickDelay = fastplace.delay.get();
                }
            } else {
                this.rightClickDelay = 4;
            }

            if (!MinecraftInstance.mc.player.isHandsBusy()) {
                if (MinecraftInstance.mc.hitResult == null) {
                    LOGGER.warn("Null returned as 'hitResult', this shouldn't happen!");
                }

                InteractionHand[] ainteractionhand = InteractionHand.values();

                for (InteractionHand interactionhand : ainteractionhand) {
                    net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered clickinputevent = ForgeHooksClient.onClickInput(1, MinecraftInstance.mc.options.keyUse, interactionhand);
                    if (clickinputevent.isCanceled()) {
                        if (clickinputevent.shouldSwingHand()) {
                            MinecraftInstance.mc.player.swing(interactionhand);
                        }

                        return;
                    }

                    ItemStack itemstack = MinecraftInstance.mc.player.getItemInHand(interactionhand);
                    if (MinecraftInstance.mc.hitResult != null) {
                        switch (MinecraftInstance.mc.hitResult.getType()) {
                            case ENTITY:
                                EntityHitResult entityhitresult = (EntityHitResult) MinecraftInstance.mc.hitResult;
                                Entity entity = entityhitresult.getEntity();
                                if (!MinecraftInstance.mc.level.getWorldBorder().isWithinBounds(entity.blockPosition())) {
                                    return;
                                }

                                InteractionResult interactionresult2 = MinecraftInstance.mc
                                        .gameMode
                                        .interactAt(MinecraftInstance.mc.player, entity, entityhitresult, interactionhand);
                                if (!interactionresult2.consumesAction()) {
                                    interactionresult2 = MinecraftInstance.mc.gameMode.interact(MinecraftInstance.mc.player, entity, interactionhand);
                                }

                                if (interactionresult2.consumesAction()) {
                                    if (interactionresult2.shouldSwing() && clickinputevent.shouldSwingHand()) {
                                        MinecraftInstance.mc.player.swing(interactionhand);
                                    }

                                    return;
                                }
                                break;
                            case BLOCK:
                                BlockHitResult blockhitresult = (BlockHitResult) MinecraftInstance.mc.hitResult;
                                int i = itemstack.getCount();
                                InteractionResult interactionresult = MinecraftInstance.mc
                                        .gameMode
                                        .useItemOn(MinecraftInstance.mc.player, interactionhand, blockhitresult);
                                if (interactionresult.consumesAction()) {
                                    if (interactionresult.shouldSwing()) {
                                        if (clickinputevent.shouldSwingHand()) {
                                            MinecraftInstance.mc.player.swing(interactionhand);
                                        }

                                        if (!itemstack.isEmpty() && (itemstack.getCount() != i || MinecraftInstance.mc.gameMode.hasInfiniteItems())) {
                                            MinecraftInstance.mc.gameRenderer.itemInHandRenderer.itemUsed(interactionhand);
                                        }
                                    }

                                    return;
                                }

                                if (interactionresult == InteractionResult.FAIL) {
                                    return;
                                }
                        }
                    }

                    if (itemstack.isEmpty() && (MinecraftInstance.mc.hitResult == null || MinecraftInstance.mc.hitResult.getType() == Type.MISS)) {
                        ForgeHooks.onEmptyClick(MinecraftInstance.mc.player, interactionhand);
                    }

                    if (!itemstack.isEmpty()) {
                        InteractionResult interactionresult1 = MinecraftInstance.mc
                                .gameMode
                                .useItem(MinecraftInstance.mc.player, interactionhand);
                        if (interactionresult1.consumesAction()) {
                            if (interactionresult1.shouldSwing()) {
                                MinecraftInstance.mc.player.swing(interactionhand);
                            }

                            MinecraftInstance.mc.gameRenderer.itemInHandRenderer.itemUsed(interactionhand);
                            return;
                        }
                    }
                }
            }
        }
    }

    @Inject(
            method = {"close"},
            at = {@At(
                    value = "HEAD",
                    target = "Lnet/minecraft/client/Minecraft;close()V",
                    ordinal = 0
            )}
    )
    private void close(CallbackInfo ci) {
        MinecraftInstance.XPowerClient.onStop();
    }

    @Inject(
            method = {"tick"},
            at = {@At("HEAD")}
    )
    private void tickPre(CallbackInfo ci) {
        if (XPowerClient.Instance != null && XPowerClient.Instance.eventManager != null) {
            XPowerClient.Instance.eventManager.callEvent(new RunTicksEvent(EventType.PRE));
        }
    }

    @Inject(
            method = {"tick"},
            at = {@At("TAIL")}
    )
    private void tickPost(CallbackInfo ci) {
        if (XPowerClient.Instance != null && XPowerClient.Instance.eventManager != null) {
            XPowerClient.Instance.eventManager.callEvent(new RunTicksEvent(EventType.POST));
        }
    }
}
