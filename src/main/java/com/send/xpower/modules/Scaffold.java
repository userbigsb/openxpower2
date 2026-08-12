package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.Render2DEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.OldNaming;
import com.send.xpower.utils.item.FakeItemRender;
import com.send.xpower.utils.player.rotation.RotationUtils;
import com.send.xpower.utils.player.rotation.Vector2f;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class Scaffold extends Module {
    public final BoolValue SilentRotation = new BoolValue("SilentRotation", true);
    public final BoolValue Swing = new BoolValue("Swing", true);
    public final FloatValue XzRange = new FloatValue("XzRange", 0.1F, 0.1F, 1.0F);
    public final FloatValue YRange = new FloatValue("YRange", 0.1F, 0.1F, 1.0F);
    private final BoolValue autoBlock = new BoolValue("AutoBlock", true);
    private final BoolValue sameY = new BoolValue("SameY", false);
    private final BoolValue MoveFix = new BoolValue("MoveFix", false);
    private final IntValue keepLengthValue = new IntValue("KeepRotation", 0, 0, 20);
    private BlockPos targetBlockPos = null;
    private Direction targetDirection = null;
    private Vec3 targetVec3 = null;
    private double lastGroundY;
    private int slot;
    public Vector2f rotation;

    public Scaffold() {
        super("Scaffold", Category.World, 70);
        this.addValue(this.autoBlock);
        this.addValue(this.sameY);
        this.addValue(this.MoveFix);
        this.addValue(this.keepLengthValue);
        this.addValue(this.SilentRotation);
        this.addValue(this.Swing);
        this.addValue(this.XzRange);
        this.addValue(this.YRange);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        LocalPlayer localplayer = mc.player;
        if (localplayer != null && mc.level != null && !XPowerClient.moduleManager.getModule(Stuck.class).getState()) {
            if (this.autoBlock.get() && !(localplayer.getMainHandItem().getItem() instanceof BlockItem)) {
                for (int i = 0; i < 9; i++) {
                    ItemStack itemstack = localplayer.getInventory().getItem(i);
                    if (itemstack.getItem() instanceof BlockItem) {
                        localplayer.getInventory().selected = i;
                        break;
                    }
                }

                if (!(localplayer.getMainHandItem().getItem() instanceof BlockItem)) {
                    return;
                }
            }

            if (FakeItemRender.fakeItem == -1 && this.autoBlock.get()) {
                FakeItemRender.fakeItem = this.slot;
            }

            if (localplayer.onGround()) {
                this.lastGroundY = localplayer.getY();
            }

            BlockPos blockpos;
            if (this.sameY.get()) {
                if (this.lastGroundY < localplayer.getY() && localplayer.getY() - this.lastGroundY <= 4.0) {
                    blockpos = new BlockPos((int) localplayer.getX(), (int) (this.lastGroundY - 1.0), (int) localplayer.getZ());
                } else {
                    blockpos = localplayer.blockPosition().below();
                }
            } else {
                blockpos = localplayer.blockPosition().below();
            }

            this.search(blockpos, localplayer);
            if (this.targetBlockPos != null && this.targetDirection != null && this.targetVec3 != null) {
                InteractionResult interactionresult = mc.gameMode
                        .useItemOn(
                                localplayer, InteractionHand.MAIN_HAND, new BlockHitResult(this.targetVec3, this.targetDirection, this.targetBlockPos, false)
                        );
                if (interactionresult == InteractionResult.SUCCESS && this.Swing.get()) {
                    localplayer.swing(InteractionHand.MAIN_HAND);
                }

                this.targetBlockPos = null;
                this.targetDirection = null;
                this.targetVec3 = null;
            }
        }
    }

    private void search(BlockPos blockPosition, LocalPlayer player) {
        // 1.20.1: getMaterial().isReplaceable() -> canBeReplaced()
        if (mc.level.getBlockState(blockPosition).canBeReplaced()) {
            Vec3 vec3 = new Vec3(player.getX(), player.getEyeY(), player.getZ());

            for (Direction direction : Direction.values()) {
                BlockPos blockpos = blockPosition.relative(direction);
                BlockState blockstate = mc.level.getBlockState(blockpos);
                // 1.20.1: 移除 Material 检查，用 blockstate.isAir() 和 canBeReplaced()
                if (!blockstate.isAir() && !blockstate.canBeReplaced()) {
                    Vec3 vec31 = Vec3.atLowerCornerOf(blockPosition)
                            .add((double) this.XzRange.get(), (double) this.YRange.get(), (double) this.XzRange.get())
                            .add(Vec3.atLowerCornerOf(direction.getNormal()).scale(1.0));
                    double d0 = vec31.x - vec3.x;
                    double d1 = vec31.y - vec3.y;
                    double d2 = vec31.z - vec3.z;
                    rotation = new Vector2f(
                            (float) Mth.wrapDegrees(Math.toDegrees(Mth.atan2(d2, d0)) - 90.0),
                            (float) Mth.wrapDegrees(-Math.toDegrees(Mth.atan2(d1, (double) Mth.sqrt((float) (d0 * d0 + d2 * d2)))))
                    );
                    if (!this.SilentRotation.get()) {
                        mc.player.connection.send(OldNaming.C05PacketPlayerLook(rotation.x,rotation.y,player.onGround()));
                    }

                    this.targetBlockPos = blockpos;
                    this.targetDirection = direction.getOpposite();
                    this.targetVec3 = vec31;
                    return;
                }
            }
        }
    }

    @EventTarget
    private void onRender2D(Render2DEvent event) {
        // 1.20.1: 使用 GuiGraphics 而不是 PoseStack
        // 注意：需要修改事件传递 GuiGraphics
        LocalPlayer localplayer = mc.player;
        if (localplayer != null) {
            ItemStack itemstack = localplayer.getMainHandItem();
            if (itemstack.getItem() instanceof BlockItem) {
                int i = 0;

                for (int j = 0; j < 9; j++) {
                    ItemStack itemstack1 = localplayer.getInventory().getItem(j);
                    if (itemstack1.getItem() instanceof BlockItem && itemstack1.getItem() == itemstack.getItem()) {
                        i += itemstack1.getCount();
                    }
                }

                String s = "Blocks: " + itemstack.getCount() + " / " + i;
                int i1 = mc.getWindow().getGuiScaledWidth();
                int k = mc.getWindow().getGuiScaledHeight();
                int l = mc.font.width(s);

                // 1.20.1: 使用 event.getGuiGraphics() 绘制
                // 假设 Render2DEvent 有 getGuiGraphics() 方法
                new GuiGraphics(mc,mc.renderBuffers().bufferSource()).drawString(
                        mc.font,
                        s,
                        (float) i1 / 2.0F - (float) l / 2.0F,
                        (float) k / 2.0F + 20.0F,
                        16777215,
                        true
                );
            }
        }
    }


    @Override
    public void onDisabler() {
        if (this.autoBlock.get()) {
            if (mc.player != null) {
                mc.player.getInventory().selected = this.slot;
            }
            FakeItemRender.fakeItem = -1;
        }
    }

    @Override
    public void onEnabled() {
        if (this.autoBlock.get() && mc.player != null) {
            this.slot = mc.player.getInventory().selected;
        }
    }
}