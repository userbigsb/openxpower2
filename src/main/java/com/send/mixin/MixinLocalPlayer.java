package com.send.mixin;

import com.send.xpower.XPowerClient;
import com.send.xpower.events.MotionEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventType;
import com.send.xpower.modules.NoSlow;
import com.send.xpower.modules.Sprint;
import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.OldNaming;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.*;

@Mixin(
        value = {LocalPlayer.class},
        priority = 1
)
public abstract class MixinLocalPlayer extends AbstractClientPlayer {
    @Shadow
    @Final
    public ClientPacketListener connection;
    @Shadow
    public Input input;
    @Unique
    public int openxpower$sprintTime;
    @Shadow
    @Final
    protected Minecraft minecraft;
    @Shadow
    protected int sprintTriggerTime;
    @Shadow
    private boolean wasSprinting;
    @Shadow
    private boolean wasShiftKeyDown;
    @Shadow
    private int positionReminder;
    @Shadow
    private float xRotLast;
    @Shadow
    private double zLast;
    @Shadow
    private double yLast1;
    @Shadow
    private double xLast;
    @Shadow
    private boolean lastOnGround;
    @Shadow
    private float yRotLast;
    @Shadow
    private boolean autoJumpEnabled;
    @Shadow
    private boolean crouching;
    @Shadow
    private int autoJumpTime;
    @Shadow
    private boolean wasFallFlying;
    @Shadow
    private int waterVisionTime;
    @Shadow
    private int jumpRidingTicks;
    @Shadow
    private float jumpRidingScale;

    public MixinLocalPlayer() {
        super(null, null);
    }

    @Shadow
    protected abstract boolean isControlledCamera();

    @Shadow
    protected abstract void handleNetherPortalClient();

    @Shadow
    protected abstract boolean hasEnoughImpulseToStartSprinting();

    @Shadow
    public abstract boolean isMovingSlowly();

    @Shadow
    protected abstract void sendRidingJump();

    @Unique
    public boolean openxpower$isRidingJumpable() {
        return this.getVehicle() instanceof PlayerRideableJumping && this.jumpRidingTicks >= 0;
    }

    @Shadow
    public abstract float getJumpRidingScale();

    @Shadow
    protected abstract void sendIsSprintingIfNeeded();

    @Shadow
    protected abstract void moveTowardsClosestSpace(double var1, double var3);

    /**
     * @author
     * @reason
     */
    @Overwrite
    private void sendPosition() {
        MotionEvent eventPre = new MotionEvent(EventType.PRE, this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot(), this.onGround());
        XPowerClient.Instance.eventManager.callEvent(eventPre);
        if (eventPre.isCancelled()) {
            XPowerClient.Instance.eventManager.callEvent(new MotionEvent(EventType.POST, eventPre.getYaw(), eventPre.getPitch()));
        } else {
            this.sendIsSprintingIfNeeded();
            boolean flag3 = this.isShiftKeyDown();
            if (flag3 != this.wasShiftKeyDown) {
                Action serverboundplayercommandpacket$action1 = flag3 ? Action.PRESS_SHIFT_KEY : Action.RELEASE_SHIFT_KEY;
                this.connection.send(new ServerboundPlayerCommandPacket(this, serverboundplayercommandpacket$action1));
                this.wasShiftKeyDown = flag3;
            }

            if (this.isControlledCamera()) {
                double d4 = eventPre.getX() - this.xLast;
                double d0 = eventPre.getY() - this.yLast1;
                double d1 = eventPre.getZ() - this.zLast;
                double d2 = (double)(eventPre.getYaw() - this.yRotLast);
                double d3 = (double)(eventPre.getPitch() - this.xRotLast);
                this.positionReminder++;
                boolean flag1 = Mth.lengthSquared(d4, d0, d1) > Mth.square(2.0E-4) || this.positionReminder >= 20;
                boolean flag2 = d2 != 0.0 || d3 != 0.0;
                if (this.isPassenger()) {
                    Vec3 vec3 = this.getDeltaMovement();
                    this.connection.send(new ServerboundMovePlayerPacket.PosRot(vec3.x, -999.0, vec3.z, eventPre.getYaw(), eventPre.getPitch(), eventPre.isOnGround()));
                    flag1 = false;
                } else if (flag1 && flag2) {
                    this.connection
                            .send(new ServerboundMovePlayerPacket.PosRot(eventPre.getX(), eventPre.getY(), eventPre.getZ(), eventPre.getYaw(), eventPre.getPitch(), eventPre.isOnGround()));
                } else if (flag1) {
                    this.connection.send(new ServerboundMovePlayerPacket.Pos(eventPre.getX(), eventPre.getY(), eventPre.getZ(), eventPre.isOnGround()));
                } else if (flag2) {
                    this.connection.send(new ServerboundMovePlayerPacket.Rot(eventPre.getYaw(), eventPre.getPitch(), eventPre.isOnGround()));
                } else if (this.lastOnGround != eventPre.isOnGround()) {
                    this.connection.send(new ServerboundMovePlayerPacket.StatusOnly(eventPre.isOnGround()));
                }

                if (flag1) {
                    this.xLast = eventPre.getX();
                    this.yLast1 = eventPre.getY();
                    this.zLast = eventPre.getZ();
                    this.positionReminder = 0;
                }

                if (flag2) {
                    this.yRotLast = eventPre.getYaw();
                    this.xRotLast = eventPre.getPitch();
                }

                this.lastOnGround = eventPre.isOnGround();
                this.autoJumpEnabled = (Boolean)this.minecraft.options.autoJump().get();
            }

            XPowerClient.Instance.eventManager.callEvent(new MotionEvent(EventType.POST, eventPre.getYaw(), eventPre.getPitch()));
        }
    }

    /**
     * @author
     * @reason
     */
    @Overwrite
    public void aiStep() {
        UpdateEvent updateevent = new UpdateEvent();
        MinecraftInstance.XPowerClient.eventManager.callEvent(updateevent);
        this.openxpower$sprintTime++;
        if (this.sprintTriggerTime > 0) {
            this.sprintTriggerTime--;
        }

        this.handleNetherPortalClient();
        boolean flag = this.input.jumping;
        boolean flag1 = this.input.shiftKeyDown;
        boolean flag2 = this.hasEnoughImpulseToStartSprinting();
        this.crouching = !this.getAbilities().flying
                && !this.isSwimming()
                && this.canEnterPose(Pose.CROUCHING)
                && (this.isShiftKeyDown() || !this.isSleeping() && !this.canEnterPose(Pose.STANDING));
        this.input.tick(this.isMovingSlowly(),1);
        ForgeHooksClient.onMovementInputUpdate(this, this.input);
        this.minecraft.getTutorial().onInput(this.input);
        if (this.isUsingItem() && !this.isPassenger()) {
            NoSlow noslow = MinecraftInstance.XPowerClient.moduleManager.getModule(NoSlow.class);
            Input input = this.input;
            if (noslow.getState()) {
                input.leftImpulse = input.leftImpulse * noslow.leftImpulse.get();
                input.forwardImpulse = input.forwardImpulse * noslow.forwardImpulse.get();
            } else {
                input.leftImpulse *= 0.2F;
                input.forwardImpulse *= 0.2F;
            }

            this.sprintTriggerTime = 0;
        }

        boolean flag5 = false;
        if (this.autoJumpTime > 0) {
            this.autoJumpTime--;
            flag5 = true;
            this.input.jumping = true;
        }

        if (!this.noPhysics) {
            this.moveTowardsClosestSpace(this.getX() - (double) this.getBbWidth() * 0.35, this.getZ() + (double) this.getBbWidth() * 0.35);
            this.moveTowardsClosestSpace(this.getX() - (double) this.getBbWidth() * 0.35, this.getZ() - (double) this.getBbWidth() * 0.35);
            this.moveTowardsClosestSpace(this.getX() + (double) this.getBbWidth() * 0.35, this.getZ() - (double) this.getBbWidth() * 0.35);
            this.moveTowardsClosestSpace(this.getX() + (double) this.getBbWidth() * 0.35, this.getZ() + (double) this.getBbWidth() * 0.35);
        }

        if (flag1) {
            this.sprintTriggerTime = 0;
        }

        boolean flag6 = (float) this.getFoodData().getFoodLevel() > 6.0F || this.getAbilities().mayfly;
        if ((this.onGround() || this.isUnderWater())
                && !flag1
                && !flag2
                && this.hasEnoughImpulseToStartSprinting()
                && !this.isSprinting()
                && flag6
                && !this.isUsingItem()
                && !this.hasEffect(MobEffects.BLINDNESS)) {
            if (this.sprintTriggerTime <= 0 && !this.minecraft.options.keySprint.isDown()) {
                this.sprintTriggerTime = 7;
            } else {
                this.setSprinting(true);
            }
        }

        if (MinecraftInstance.XPowerClient.moduleManager.getModule(Sprint.class).isSprint()) {
            this.setSprinting(true);
        } else if (!this.isSprinting()
                && (!this.isInWater() || this.isUnderWater())
                && this.hasEnoughImpulseToStartSprinting()
                && flag6
                && (MinecraftInstance.XPowerClient.moduleManager.getModule(NoSlow.class).getState() || !this.isUsingItem())
                && !this.hasEffect(MobEffects.BLINDNESS)
                && this.minecraft.options.keySprint.isDown()) {
            this.setSprinting(true);
        }



        if (this.isSprinting()) {
            boolean flag3 = !this.input.hasForwardImpulse() || !flag6;
            boolean flag4 = flag3 || this.horizontalCollision && !this.minorHorizontalCollision || this.isInWater() && !this.isUnderWater();
            if (this.isSwimming()) {
                if (!this.onGround() && !this.input.shiftKeyDown && flag3 || !this.isInWater()) {
                    this.setSprinting(false);
                }
            } else if (flag4) {
                this.setSprinting(false);
            }
        }

        boolean flag7 = false;
        if (this.getAbilities().mayfly) {
            if (this.minecraft.gameMode.isAlwaysFlying()) {
                if (!this.getAbilities().flying) {
                    this.getAbilities().flying = true;
                    flag7 = true;
                    this.onUpdateAbilities();
                }
            } else if (!flag && this.input.jumping && !flag5) {
                if (this.jumpTriggerTime == 0) {
                    this.jumpTriggerTime = 7;
                } else if (!this.isSwimming()) {
                    this.getAbilities().flying = !this.getAbilities().flying;
                    flag7 = true;
                    this.onUpdateAbilities();
                    this.jumpTriggerTime = 0;
                }
            }
        }

        if (this.input.jumping && !flag7 && !flag && !this.getAbilities().flying && !this.isPassenger() && !this.onClimbable()) {
            ItemStack itemstack = this.getItemBySlot(EquipmentSlot.CHEST);
            if (itemstack.canElytraFly(this) && this.tryToStartFallFlying()) {
                this.connection.send(OldNaming.C0BPacketEntityAction(this, Action.START_FALL_FLYING));
            }
        }

        this.wasFallFlying = this.isFallFlying();
        if (this.isInWater() && this.input.shiftKeyDown && this.isAffectedByFluids()) {
            this.goDownInWater();
        }

        if (this.isEyeInFluid(FluidTags.WATER)) {
            int i = this.isSpectator() ? 10 : 1;
            this.waterVisionTime = Mth.clamp(this.waterVisionTime + i, 0, 600);
        } else if (this.waterVisionTime > 0) {
            this.isEyeInFluid(FluidTags.WATER);
            this.waterVisionTime = Mth.clamp(this.waterVisionTime - 10, 0, 600);
        }

        if (this.getAbilities().flying && this.isControlledCamera()) {
            int j = 0;
            if (this.input.shiftKeyDown) {
                j--;
            }

            if (this.input.jumping) {
                j++;
            }

            if (j != 0) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, (double) ((float) j * this.getAbilities().getFlyingSpeed() * 3.0F), 0.0));
            }
        }

        if (this.openxpower$isRidingJumpable()) {
            PlayerRideableJumping playerrideablejumping = (PlayerRideableJumping) this.getVehicle();
            if (this.jumpRidingTicks < 0) {
                this.jumpRidingTicks++;
                if (this.jumpRidingTicks == 0) {
                    this.jumpRidingScale = 0.0F;
                }
            }

            if (flag && !this.input.jumping) {
                this.jumpRidingTicks = -10;
                playerrideablejumping.onPlayerJump(Mth.floor(this.getJumpRidingScale() * 100.0F));
                this.sendRidingJump();
            } else if (!flag && this.input.jumping) {
                this.jumpRidingTicks = 0;
                this.jumpRidingScale = 0.0F;
            } else if (flag) {
                this.jumpRidingTicks++;
                if (this.jumpRidingTicks < 10) {
                    this.jumpRidingScale = (float) this.jumpRidingTicks * 0.1F;
                } else {
                    this.jumpRidingScale = 0.8F + 2.0F / (float) (this.jumpRidingTicks - 9) * 0.1F;
                }
            }
        } else {
            this.jumpRidingScale = 0.0F;
        }

        super.aiStep();
        if (this.onGround() && this.getAbilities().flying && !this.minecraft.gameMode.isAlwaysFlying()) {
            this.getAbilities().flying = false;
            this.onUpdateAbilities();
        }
    }


}
