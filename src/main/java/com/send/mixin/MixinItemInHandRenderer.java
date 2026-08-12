package com.send.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis; // 添加这个导入
import com.send.xpower.modules.Animations;
import com.send.xpower.modules.Killaura;
import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.item.FakeItemRender;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(
        value = {ItemInHandRenderer.class},
        priority = 1
)
public abstract class MixinItemInHandRenderer {
    @Shadow
    private float mainHandHeight;
    @Shadow
    private float offHandHeight;
    @Shadow
    private ItemStack mainHandItem;
    @Shadow
    private float oOffHandHeight;
    @Shadow
    private float oMainHandHeight;
    @Shadow
    private ItemStack offHandItem;

    @Shadow
    protected abstract void renderPlayerArm(PoseStack var1, MultiBufferSource var2, int var3, float var4, float var5, HumanoidArm var6);

    @Shadow
    protected abstract void renderTwoHandedMap(PoseStack var1, MultiBufferSource var2, int var3, float var4, float var5, float var6);

    @Shadow
    protected abstract void renderOneHandedMap(PoseStack var1, MultiBufferSource var2, int var3, float var4, HumanoidArm var5, float var6, ItemStack var7);

    @Shadow
    protected abstract void applyItemArmTransform(PoseStack var1, HumanoidArm var2, float var3);

    @Shadow
    protected abstract void applyItemArmAttackTransform(PoseStack var1, HumanoidArm var2, float var3);

    @Shadow
    public abstract void renderItem(LivingEntity var1, ItemStack var2, ItemDisplayContext var3, boolean var4, PoseStack var5, MultiBufferSource var6, int var7);

    @Shadow
    protected abstract void applyEatTransform(PoseStack var1, float var2, HumanoidArm var3, ItemStack var4);

    /**
     * @author
     * @reason
     */
    @Overwrite
    public void tick() {
        this.oMainHandHeight = this.mainHandHeight;
        this.oOffHandHeight = this.offHandHeight;
        LocalPlayer localplayer = MinecraftInstance.mc.player;
        ItemStack itemstack = localplayer.getMainHandItem();
        ItemStack itemstack1 = localplayer.getOffhandItem();
        if (ItemStack.matches(this.mainHandItem, itemstack)) {
            this.mainHandItem = itemstack;
        }

        if (ItemStack.matches(this.offHandItem, itemstack1)) {
            this.offHandItem = itemstack1;
        }

        if (FakeItemRender.fakeItem != -1) {
            itemstack = (ItemStack) localplayer.getInventory().items.get(FakeItemRender.fakeItem);
        }

        if (localplayer.isHandsBusy()) {
            this.mainHandHeight = Mth.clamp(this.mainHandHeight - 0.4F, 0.0F, 1.0F);
            this.offHandHeight = Mth.clamp(this.offHandHeight - 0.4F, 0.0F, 1.0F);
        } else {
            float f = localplayer.getAttackStrengthScale(1.0F);
            boolean flag = ForgeHooksClient.shouldCauseReequipAnimation(this.mainHandItem, itemstack, localplayer.getInventory().selected);
            boolean flag1 = ForgeHooksClient.shouldCauseReequipAnimation(this.offHandItem, itemstack1, -1);
            if (!flag && this.mainHandItem != itemstack) {
                this.mainHandItem = itemstack;
            }

            if (!flag1 && this.offHandItem != itemstack1) {
                this.offHandItem = itemstack1;
            }

            this.mainHandHeight = this.mainHandHeight + Mth.clamp((!flag ? f * f * f : 0.0F) - this.mainHandHeight, -0.4F, 0.4F);
            this.offHandHeight = this.offHandHeight + Mth.clamp((float) (!flag1 ? 1 : 0) - this.offHandHeight, -0.4F, 0.4F);
        }

        if (this.mainHandHeight < 0.1F) {
            this.mainHandItem = itemstack;
        }

        if (this.offHandHeight < 0.1F) {
            this.offHandItem = itemstack1;
        }
    }

    /**
     * @author 1
     * @reason 1
     */
    @Overwrite
    private void renderArmWithItem(
            AbstractClientPlayer player,
            float partialTicks,
            float equipProgress,
            InteractionHand interactionHand,
            float swingProgress,
            ItemStack itemStack,
            float equippedProg,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int light
    ) {
        if (!player.isScoping()) {
            boolean flag = interactionHand == InteractionHand.MAIN_HAND;
            HumanoidArm humanoidarm = flag ? player.getMainArm() : player.getMainArm().getOpposite();
            Animations animations = MinecraftInstance.XPowerClient.moduleManager.getModule(Animations.class);
            poseStack.pushPose();
            if (!(player.getMainHandItem().getItem() instanceof SwordItem) || !(player.getOffhandItem().getItem() instanceof ShieldItem) || flag) {
                if (itemStack.isEmpty()) {
                    if (flag && !player.isInvisible()) {
                        this.renderPlayerArm(poseStack, multiBufferSource, light, equippedProg, swingProgress, humanoidarm);
                    }
                } else if (itemStack.is(Items.FILLED_MAP)) {
                    if (flag && this.offHandItem.isEmpty()) {
                        this.renderTwoHandedMap(poseStack, multiBufferSource, light, equipProgress, equippedProg, swingProgress);
                    } else {
                        this.renderOneHandedMap(poseStack, multiBufferSource, light, equippedProg, humanoidarm, swingProgress, itemStack);
                    }
                } else {
                    boolean flag1 = itemStack.is(Items.CROSSBOW) && CrossbowItem.isCharged(itemStack);
                    int i = humanoidarm == HumanoidArm.RIGHT ? 1 : -1;
                    if (itemStack.is(Items.CROSSBOW)) {
                        if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == interactionHand) {
                            this.applyItemArmTransform(poseStack, humanoidarm, equippedProg);
                            poseStack.translate((double) ((float) i * -0.4785682F), -0.094387F, 0.0573153F);
                            poseStack.mulPose(Axis.XP.rotationDegrees(-11.935F));
                            poseStack.mulPose(Axis.YP.rotationDegrees((float) i * 65.3F));
                            poseStack.mulPose(Axis.ZP.rotationDegrees((float) i * -9.785F));
                            float f6 = (float) itemStack.getUseDuration() - ((float) player.getUseItemRemainingTicks() - partialTicks + 1.0F);
                            float f10 = f6 / (float) CrossbowItem.getChargeDuration(itemStack);
                            f10 = Math.min(f10, 1.0F);
                            if (f10 > 0.1F) {
                                float f14 = Mth.sin((f6 - 0.1F) * 1.3F);
                                float f20 = f10 - 0.1F;
                                float f25 = f14 * f20;
                                poseStack.translate((double) (f25 * 0.0F), (double) (f25 * 0.004F), (double) (f25 * 0.0F));
                            }

                            poseStack.translate((double) (f10 * 0.0F), (double) (f10 * 0.0F), (double) (f10 * 0.04F));
                            poseStack.scale(1.0F, 1.0F, 1.0F + f10 * 0.2F);
                            poseStack.mulPose(Axis.YN.rotationDegrees((float) i * 45.0F));
                        } else {
                            float f5 = -0.4F * Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
                            float f9 = 0.2F * Mth.sin(Mth.sqrt(swingProgress) * (float) (Math.PI * 2));
                            float f13 = -0.2F * Mth.sin(swingProgress * (float) Math.PI);
                            poseStack.translate((double) ((float) i * f5), (double) f9, (double) f13);
                            this.applyItemArmTransform(poseStack, humanoidarm, equippedProg);
                            this.applyItemArmAttackTransform(poseStack, humanoidarm, swingProgress);
                            if (flag1 && swingProgress < 0.001F && flag) {
                                poseStack.translate((double) ((float) i * -0.641864F), 0.0, 0.0);
                                poseStack.mulPose(Axis.YP.rotationDegrees((float) i * 10.0F));
                            }
                        }

                        this.renderItem(
                                player,
                                itemStack,
                                i == 1 ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                                i != 1,
                                poseStack,
                                multiBufferSource,
                                light
                        );
                    } else {
                        boolean flag2 = humanoidarm == HumanoidArm.RIGHT;
                        if (player.isUsingItem() && player.getUseItemRemainingTicks() > 0 && player.getUsedItemHand() == interactionHand) {
                            switch (itemStack.getUseAnimation()) {
                                case NONE:
                                case BLOCK:
                                    this.applyItemArmTransform(poseStack, humanoidarm, equippedProg);
                                    break;
                                case EAT:
                                case DRINK:
                                    this.applyEatTransform(poseStack, partialTicks, humanoidarm, itemStack);
                                    this.applyItemArmTransform(poseStack, humanoidarm, equippedProg);
                                    break;
                                case BOW:
                                    this.applyItemArmTransform(poseStack, humanoidarm, equippedProg);
                                    poseStack.translate((double) ((float) i * -0.2785682F), 0.183444F, 0.1573153F);
                                    poseStack.mulPose(Axis.XP.rotationDegrees(-13.935F));
                                    poseStack.mulPose(Axis.YP.rotationDegrees((float) i * 35.3F));
                                    poseStack.mulPose(Axis.ZP.rotationDegrees((float) i * -9.785F));
                                    float f8 = (float) itemStack.getUseDuration() - ((float) player.getUseItemRemainingTicks() - partialTicks + 1.0F);
                                    float f12 = f8 / 20.0F;
                                    f12 = (f12 * f12 + f12 * 2.0F) / 3.0F;
                                    f12 = Math.min(f12, 1.0F);
                                    if (f12 > 0.1F) {
                                        float f19 = Mth.sin((f8 - 0.1F) * 1.3F);
                                        float f24 = f12 - 0.1F;
                                        float f26 = f19 * f24;
                                        poseStack.translate((double) (f26 * 0.0F), (double) (f26 * 0.004F), (double) (f26 * 0.0F));
                                    }

                                    poseStack.translate((double) (f12 * 0.0F), (double) (f12 * 0.0F), (double) (f12 * 0.04F));
                                    poseStack.scale(1.0F, 1.0F, 1.0F + f12 * 0.2F);
                                    poseStack.mulPose(Axis.YN.rotationDegrees((float) i * 45.0F));
                                    break;
                                case SPEAR:
                                    this.applyItemArmTransform(poseStack, humanoidarm, equippedProg);
                                    poseStack.translate((double) ((float) i * -0.5F), 0.7F, 0.1F);
                                    poseStack.mulPose(Axis.XP.rotationDegrees(-55.0F));
                                    poseStack.mulPose(Axis.YP.rotationDegrees((float) i * 35.3F));
                                    poseStack.mulPose(Axis.ZP.rotationDegrees((float) i * -9.785F));
                                    float f7 = (float) itemStack.getUseDuration() - ((float) player.getUseItemRemainingTicks() - partialTicks + 1.0F);
                                    float f11 = f7 / 10.0F;
                                    f11 = Math.min(f11, 1.0F);
                                    if (f11 > 0.1F) {
                                        float f18 = Mth.sin((f7 - 0.1F) * 1.3F);
                                        float f23 = f11 - 0.1F;
                                        float f4 = f18 * f23;
                                        poseStack.translate((double) (f4 * 0.0F), (double) (f4 * 0.004F), (double) (f4 * 0.0F));
                                    }

                                    poseStack.translate(0.0, 0.0, (double) (f11 * 0.2F));
                                    poseStack.scale(1.0F, 1.0F, 1.0F + f11 * 0.2F);
                                    poseStack.mulPose(Axis.YN.rotationDegrees((float) i * 45.0F));
                            }
                        } else if ((
                                player.isUsingItem()
                                        || MinecraftInstance.mc.options.keyUse.isDown()
                                        || animations.KillauraAutoBlock.get() && MinecraftInstance.XPowerClient.moduleManager.getModule(Killaura.class).AllTarget != null
                        )
                                && player.getMainHandItem().getItem() instanceof SwordItem
                                && animations.BlockOnlySword.get()
                                && !animations.BlockMods.get().equals("None")) {
                            String s = animations.BlockMods.get().toLowerCase();
                            switch (s) {
                                case "1.7":
                                    poseStack.translate((double) ((float) i * 0.56F), (double) (-0.52F + equippedProg * -0.6F), -0.72F);
                                    float f17 = Mth.sin(swingProgress * swingProgress * (float) Math.PI);
                                    float f22 = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
                                    poseStack.mulPose(Axis.YP.rotationDegrees((float) i * (45.0F + f17 * -20.0F)));
                                    poseStack.mulPose(Axis.ZP.rotationDegrees((float) i * f22 * -20.0F));
                                    poseStack.mulPose(Axis.XP.rotationDegrees(f22 * -80.0F));
                                    poseStack.mulPose(Axis.YP.rotationDegrees((float) i * -45.0F));
                                    poseStack.scale(0.9F, 0.9F, 0.9F);
                                    poseStack.translate(-0.2F, 0.126F, 0.2F);
                                    poseStack.mulPose(Axis.XP.rotationDegrees(-102.25F));
                                    poseStack.mulPose(Axis.YP.rotationDegrees((float) i * 15.0F));
                                    poseStack.mulPose(Axis.ZP.rotationDegrees((float) i * 80.0F));
                                    break;
                                case "1.8":
                                    poseStack.translate((double) ((float) i * 0.56F), (double) (-0.52F + equippedProg * -0.6F), -0.72F);
                                    poseStack.translate((double) ((float) i * -0.1414214F), 0.08F, 0.1414214F);
                                    poseStack.mulPose(Axis.XP.rotationDegrees(-102.25F));
                                    poseStack.mulPose(Axis.YP.rotationDegrees((float) i * 13.365F));
                                    poseStack.mulPose(Axis.ZP.rotationDegrees((float) i * 78.05F));
                                    float f16 = Mth.sin(swingProgress * swingProgress * (float) Math.PI);
                                    float f21 = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
                                    poseStack.mulPose(Axis.YP.rotationDegrees(f16 * -20.0F));
                                    poseStack.mulPose(Axis.ZP.rotationDegrees(f21 * -20.0F));
                                    poseStack.mulPose(Axis.XP.rotationDegrees(f21 * -80.0F));
                                    break;
                                case "push":
                                    poseStack.translate((double) ((float) i * 0.56F), (double) (-0.52F + equippedProg * -0.6F), -0.72F);
                                    poseStack.translate((double) ((float) i * -0.1414214F), 0.08F, 0.1414214F);
                                    poseStack.mulPose(Axis.XP.rotationDegrees(-102.25F));
                                    poseStack.mulPose(Axis.YP.rotationDegrees((float) i * 13.365F));
                                    poseStack.mulPose(Axis.ZP.rotationDegrees((float) i * 78.05F));
                                    float f15 = Mth.sin(swingProgress * swingProgress * (float) Math.PI);
                                    float f3 = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
                                    poseStack.mulPose(Axis.XP.rotationDegrees(f15 * -10.0F));
                                    poseStack.mulPose(Axis.YP.rotationDegrees(f15 * -10.0F));
                                    poseStack.mulPose(Axis.ZP.rotationDegrees(f15 * -10.0F));
                                    poseStack.mulPose(Axis.XP.rotationDegrees(f3 * -10.0F));
                                    poseStack.mulPose(Axis.YP.rotationDegrees(f3 * -10.0F));
                                    poseStack.mulPose(Axis.ZP.rotationDegrees(f3 * -10.0F));
                            }
                        } else if (player.isAutoSpinAttack()) {
                            this.applyItemArmTransform(poseStack, humanoidarm, equippedProg);
                            poseStack.translate((double) ((float) i * -0.4F), 0.8F, 0.3F);
                            poseStack.mulPose(Axis.YP.rotationDegrees((float) i * 65.0F));
                            poseStack.mulPose(Axis.ZP.rotationDegrees((float) i * -85.0F));
                        } else {
                            float f = -0.4F * Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
                            float f1 = 0.2F * Mth.sin(Mth.sqrt(swingProgress) * (float) (Math.PI * 2));
                            float f2 = -0.2F * Mth.sin(swingProgress * (float) Math.PI);
                            poseStack.translate((double) ((float) i * f), (double) f1, (double) f2);
                            this.applyItemArmTransform(poseStack, humanoidarm, equippedProg);
                            this.applyItemArmAttackTransform(poseStack, humanoidarm, swingProgress);
                        }

                        this.renderItem(
                                player,
                                itemStack,
                                flag2 ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                                !flag2,
                                poseStack,
                                multiBufferSource,
                                light
                        );
                    }
                }
            }

            poseStack.popPose();
        }
    }
}
