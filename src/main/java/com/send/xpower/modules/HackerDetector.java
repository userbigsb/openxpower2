package com.send.xpower.modules;

import com.send.xpower.api.FriendManager;
import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.WorldEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.MoveUtils;
import com.send.xpower.utils.timer.MSTimer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.AABB;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class HackerDetector extends Module {
    private static final CopyOnWriteArrayList<String> hackers = new CopyOnWriteArrayList<>();
    private static final BoolValue debugModeValue = new BoolValue("Debug", true);
    private static final BoolValue notifyValue = new BoolValue("Notify", true);
    private static final BoolValue noHacker = new BoolValue("noHacker", true);
    private static final IntValue vlValue = new IntValue("VL", 30, 10, 50);
    private final ConcurrentHashMap<Player, HackerData> hackerDataMap = new ConcurrentHashMap<>();
    private final BoolValue reachCheck = new BoolValue("Reach", true);
    private final BoolValue timerCheck = new BoolValue("Timer", true);
    private final BoolValue velocityCheck = new BoolValue("Velocity", true);
    private final BoolValue autoClickCheck = new BoolValue("AutoClick", true);
    private final BoolValue flightCheck = new BoolValue("Flight", true);
    private final BoolValue speedCheck = new BoolValue("Speed", true);
    private final BoolValue noSlowCheck = new BoolValue("NoSlow", true);
    private final BoolValue legitScaffoldCheck = new BoolValue("LegitScaffold", true);
    private final BoolValue attackUseCheck = new BoolValue("AttackUseCheck", true);
    private final BoolValue detailedVL = new BoolValue("DetailedVL", false);
    private final MSTimer timePassed = new MSTimer();
    private short sneakFlag = 0;

    public HackerDetector() {
        super("HackerDetector", Category.Client);
        this.addValue(this.reachCheck);
        this.addValue(this.timerCheck);
        this.addValue(this.velocityCheck);
        this.addValue(this.autoClickCheck);
        this.addValue(this.flightCheck);
        this.addValue(this.speedCheck);
        this.addValue(this.noSlowCheck);
        this.addValue(this.legitScaffoldCheck);
        this.addValue(this.attackUseCheck);
        this.addValue(this.detailedVL);
        this.addValue(debugModeValue);
        this.addValue(notifyValue);
        this.addValue(noHacker);
        this.addValue(vlValue);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        this.hackerDataMap.keySet().removeIf(LivingEntity::isDeadOrDying);
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();
        if (!event.isCancelled() && mc.level != null) {
            if (packet instanceof ClientboundEntityEventPacket) {
                Entity entity = ((ClientboundEntityEventPacket) packet).getEntity(mc.level);
                if (entity instanceof LivingEntity) {
                    if (!(entity instanceof Player) || mc.player == null || mc.level == null) {
                        return;
                    }

                    Player player = null;
                    int i = 0;

                    for (AbstractClientPlayer abstractclientplayer : mc.level.players()) {
                        if (!(abstractclientplayer.distanceTo(entity) > 7.0F) && !abstractclientplayer.equals(entity)) {
                            i++;
                            player = abstractclientplayer;
                        }
                    }

                    if (i != 1) {
                        return;
                    }

                    HackerData hackerdetector$hackerdata1 = this.hackerDataMap.get(player);
                    if (hackerdetector$hackerdata1 == null) {
                        return;
                    }

                    if (this.reachCheck.get()) {
                        double d0 = (double) player.distanceTo(entity);
                        if (d0 > 3.3 && d0 < 3.7) {
                            hackerdetector$hackerdata1.flag("Reach (A)", 5, this.detailedVL.get() ? "(Reach: " + d0 + ")" : "");
                        } else if (d0 > 3.7) {
                            hackerdetector$hackerdata1.flag("Reach (B)", 10, this.detailedVL.get() ? "(Reach: " + d0 + ")" : "");
                        }
                    }
                }
            } else if (packet instanceof ClientboundAnimatePacket) {
                Entity entity1 = mc.level.getEntity(((ClientboundAnimatePacket) packet).getId());
                if (entity1 instanceof Player && ((ClientboundAnimatePacket) packet).getAction() == 0) {
                    HackerData hackerdetector$hackerdata = this.hackerDataMap.get(entity1);
                    if (hackerdetector$hackerdata != null) {
                        hackerdetector$hackerdata.tempCps++;
                    }
                }
            } else if (packet instanceof ClientboundTeleportEntityPacket) {
                Entity entity2 = mc.level.getEntity(((ClientboundTeleportEntityPacket) packet).getId());
                if (entity2 instanceof Player) {
                    this.checkPlayer((Player) entity2);
                }
            } else if (packet instanceof ClientboundMoveEntityPacket clientboundmoveentitypacket) {
                Entity entity3 = mc.level.getEntity(clientboundmoveentitypacket.entityId);
                if (entity3 instanceof Player) {
                    this.checkPlayer((Player) entity3);
                }
            }
        }
    }

    @Override
    public void onEnabled() {
        this.hackerDataMap.clear();
        hackers.clear();
    }

    @EventTarget
    private void onWorld(WorldEvent event) {
        this.hackerDataMap.clear();
    }

    private void checkPlayer(Player player) {
        if (player != mc.player) {
            this.hackerDataMap.computeIfAbsent(player, HackerData::new);
            HackerData hackerdetector$hackerdata = this.hackerDataMap.get(player);
            if (hackerdetector$hackerdata != null) {
                hackerdetector$hackerdata.update();
                if (hackerdetector$hackerdata.aliveTicks < 20) {
                    return;
                }

                boolean flag = true;
                if (this.timerCheck.get()) {
                    long i = System.currentTimeMillis();
                    double d0 = hackerdetector$hackerdata.packetBalance;
                    long j = i - hackerdetector$hackerdata.lastMovePacket;
                    d0 += 50.0;
                    d0 -= (double) j;
                    if (d0 >= 100.0) {
                        int k = (int) (d0 / 50.0);
                        d0 = -50.0;
                        hackerdetector$hackerdata.flag("Timer", 1, this.detailedVL.get() ? "(Overshot Timer " + k + ")" : "");
                    } else if (d0 < -1000.0) {
                        d0 = -1000.0;
                    }

                    if (d0 < 100.0) {
                        hackerdetector$hackerdata.packetBalance = d0;
                        hackerdetector$hackerdata.lastMovePacket = i;
                    }
                }

                if (this.velocityCheck.get() && player.hurtTime > 0) {
                    double d1 = Math.abs(player.xOld - player.getX());
                    double d3 = Math.abs(player.zOld - player.getZ());
                    if (player.hurtTime > 6
                            && player.hurtTime < 12
                            && d1 <= 0.1
                            && d3 <= 0.01
                            && !player.level().getBlockCollisions(player, player.getBoundingBox().inflate(0.05, 0.0, 0.05)).iterator().hasNext()) {
                        hackerdetector$hackerdata.flag("Velocity (A)", 5, this.detailedVL.get() ? "No movement detected" : "");
                    }
                }

                if (this.autoClickCheck.get()) {
                    if (hackerdetector$hackerdata.cps > 12 && hackerdetector$hackerdata.cps < 20) {
                        hackerdetector$hackerdata.flag(
                                "AutoClick (A)", 2, this.detailedVL.get() ? "High CPS(CPS: " + hackerdetector$hackerdata.cps + ")" : "High CPS"
                        );
                        flag = false;
                    } else if (hackerdetector$hackerdata.cps >= 20) {
                        hackerdetector$hackerdata.flag(
                                "AutoClick (A)", 5, this.detailedVL.get() ? "High CPS(CPS: " + hackerdetector$hackerdata.cps + ")" : "High CPS"
                        );
                    }

                    if (hackerdetector$hackerdata.cps > 6 && hackerdetector$hackerdata.cps == hackerdetector$hackerdata.preCps) {
                        hackerdetector$hackerdata.flag(
                                "AutoClick (B)", 2, this.detailedVL.get() ? "Strange CPS(CPS: " + hackerdetector$hackerdata.cps + ")" : "Strange CPS"
                        );
                        flag = false;
                    }

                    if (Math.abs(player.yHeadRot - player.yRotO) > 50.0F && player.attackAnim != 0.0F && hackerdetector$hackerdata.cps >= 3) {
                        hackerdetector$hackerdata.flag(
                                "AutoClick (C)",
                                2,
                                this.detailedVL.get()
                                        ? "Yaw Rate(CPS: " + hackerdetector$hackerdata.cps + ", yawRot: " + Math.abs(player.yHeadRot - player.yRotO) + ")"
                                        : ""
                        );
                        flag = false;
                    }
                }

                if (this.attackUseCheck.get() && player.isUsingItem() && player.attackAnim != 0.0F) {
                    hackerdetector$hackerdata.flag("AttackUse", 5, this.detailedVL.get() ? "Using item" : "");
                }

                if (this.flightCheck.get() && player.getVehicle() == null && hackerdetector$hackerdata.airTicks > 5) {
                    if (Math.abs(hackerdetector$hackerdata.motionY - hackerdetector$hackerdata.lastMotionY)
                            < (hackerdetector$hackerdata.airTicks >= 115 ? 0.001 : 0.005)) {
                        hackerdetector$hackerdata.flag(
                                "Flight (A)",
                                5,
                                this.detailedVL.get()
                                        ? "Glide(diff: " + Math.abs(hackerdetector$hackerdata.motionY - hackerdetector$hackerdata.lastMotionY) + ")"
                                        : "Glide"
                        );
                        flag = false;
                    }

                    if (hackerdetector$hackerdata.motionY > 0.52) {
                        hackerdetector$hackerdata.flag("Flight (B)", 5, this.detailedVL.get() ? "Yaxis(motY: " + hackerdetector$hackerdata.motionY + ")" : "Yaxis(A)");
                        flag = false;
                    }

                    if (hackerdetector$hackerdata.airTicks > 10 && hackerdetector$hackerdata.motionY > 0.0) {
                        hackerdetector$hackerdata.flag("Flight (C)", 5, this.detailedVL.get() ? "Yaxis(motY: " + hackerdetector$hackerdata.motionY + ")" : "Yaxis(B)");
                        flag = false;
                    }
                }

                if (this.speedCheck.get()) {
                    double d2 = Math.abs(hackerdetector$hackerdata.motionXZ);
                    if (hackerdetector$hackerdata.airTicks == 0) {
                        double d4 = 0.42;
                        if (hackerdetector$hackerdata.groundTicks < 5) {
                            d4 += 0.1;
                        }

                        if (player.isCrouching()) {
                            d4 *= 0.68;
                        }

                        if (player.hasEffect(MobEffects.MOVEMENT_SPEED)) {
                            d4 += (double) player.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier();
                            d4 *= 1.5;
                        }

                        if (d2 > d4) {
                            hackerdetector$hackerdata.flag(
                                    "Speed (A)", 5, this.detailedVL.get() ? "Ground Speed(Speed: " + d2 + ", Limit: " + d4 + ")" : "Ground Speed"
                            );
                        }
                    } else {
                        double d5 = 0.36 * Math.pow(0.985, (double) (hackerdetector$hackerdata.airTicks + 1));
                        if (hackerdetector$hackerdata.airTicks >= 115) {
                            d5 = Math.max(0.08, d5);
                        }

                        double d6 = 0.05;
                        if (player.hasEffect(MobEffects.MOVEMENT_SPEED)) {
                            d5 += (double) player.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier() * 0.05;
                            d6 *= 1.2;
                        }

                        if (player.hasEffect(MobEffects.SLOW_FALLING)) {
                            d5 += (double) player.getEffect(MobEffects.SLOW_FALLING).getAmplifier() * 0.05;
                        }

                        if (d2 - d5 > d6) {
                            hackerdetector$hackerdata.flag(
                                    "Speed (B)", 5, this.detailedVL.get() ? "Air Speed(Speed: " + d2 + ", Limit: " + d6 + ", Predict: " + d5 + ")" : "Air Speed"
                            );
                        }
                    }
                }

                if (this.noSlowCheck.get()
                        && player.isUsingItem()
                        && (hackerdetector$hackerdata.motionX > 0.7 || hackerdetector$hackerdata.motionZ > 0.7)
                        && player.hurtTime == 0) {
                    hackerdetector$hackerdata.flag(
                            "NoSlow (A)", 2, this.detailedVL.get() ? "UseItem X:" + hackerdetector$hackerdata.motionX + " Z:" + hackerdetector$hackerdata.motionZ : ""
                    );
                    flag = false;
                }

                if (this.legitScaffoldCheck.get()) {
                    if (player.isCrouching()) {
                        this.timePassed.reset();
                        this.sneakFlag++;
                    }

                    if (this.timePassed.hasTimePassed(140L)) {
                        this.sneakFlag = 0;
                    }

                    if (player.getXRot() > 75.0F && player.getXRot() < 90.0F && player.attackAnim != 0.0F && player.getMainHandItem().getItem() instanceof BlockItem) {
                        if ((double) MoveUtils.getSpeed(player) >= 0.1 && player.onGround() && this.sneakFlag > 5) {
                            hackerdetector$hackerdata.flag("LegitScaffold", 5, this.detailedVL.get() ? "LegitScaffold fast sneak" : "");
                        }

                        if ((double) MoveUtils.getSpeed(player) >= 0.21 && !player.onGround() && this.sneakFlag > 5) {
                            hackerdetector$hackerdata.flag("LegitScaffold", 5, this.detailedVL.get() ? "LegitScaffold fast sneak" : "");
                        }
                    }
                }

                if (flag) {
                    hackerdetector$hackerdata.vl = Math.max(0, hackerdetector$hackerdata.vl - 1);
                }

                if (hackerdetector$hackerdata.vl >= vlValue.get()) {
                    String s = String.join(",", hackerdetector$hackerdata.useHacks);
                    Chat.print("[HackerDetector] §f" + player.getName().getString() + " §ffailed §c" + s);
                    hackers.add(player.getName().getString());
                    if (notifyValue.get()) {
                        HUD.addNotification("", player.getName().getString() + " might use hack (" + s + ")", HUD.NotifyType.WARNING, 2000);
                    }

                    hackerdetector$hackerdata.vl = 0;
                }
            }
        }
    }

    public static class HackerData {
        private final Player player;
        private final MSTimer cpsTimer = new MSTimer();
        private final CopyOnWriteArrayList<String> useHacks = new CopyOnWriteArrayList<>();
        private double packetBalance = 0.0;
        private long lastMovePacket = System.currentTimeMillis();
        private int aliveTicks = 0;
        private int airTicks = 0;
        private int groundTicks = 0;
        private double motionX = 0.0;
        private double motionY = 0.0;
        private double motionZ = 0.0;
        private double motionXZ = 0.0;
        private double lastMotionY = 0.0;
        private int cps = 0;
        private int preCps = 0;
        private int tempCps = 0;
        private int vl = 0;

        public HackerData(Player player) {
            this.player = player;
        }

        public void update() {
            this.aliveTicks++;
            if (this.cpsTimer.hasTimePassed(1000L)) {
                this.preCps = this.cps;
                this.cps = this.tempCps;
                this.tempCps = 0;
            }

            AABB aabb = this.player.getBoundingBox();
            if (this.player.level()
                    .getBlockCollisions(this.player, new AABB(aabb.maxX, this.player.getY() - 1.0, aabb.maxZ, aabb.minX, this.player.getY(), aabb.minZ))
                    .iterator()
                    .hasNext()) {
                this.groundTicks++;
                this.airTicks = 0;
            } else {
                this.airTicks++;
                this.groundTicks = 0;
            }

            this.lastMotionY = this.motionY;
            this.motionX = this.player.getX() - this.player.xOld;
            this.motionY = this.player.getY() - this.player.yOld;
            this.motionZ = this.player.getZ() - this.player.zOld;
            this.motionXZ = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
        }

        public void flag(String type, int vlIncrement, String msg) {
            if (!FriendManager.isFriend(this.player.getName().getString())
                    && !AntiBot.botName.contains(this.player.getName().getString())
                    && (!HackerDetector.hackers.contains(this.player.getName().getString()) || !HackerDetector.noHacker.get())) {
                if (!this.useHacks.contains(type)) {
                    this.useHacks.add(type);
                }

                if (HackerDetector.debugModeValue.get()) {
                    Chat.print(
                            "[HackerDetector] §f"
                                    + this.player.getName().getString()
                                    + " §ffailed §a"
                                    + type
                                    + " §c"
                                    + msg
                                    + " §e"
                                    + this.vl
                                    + "+"
                                    + vlIncrement
                    );
                }

                if (this.vl < HackerDetector.vlValue.get()) {
                    this.vl += vlIncrement;
                }

                if (this.vl >= HackerDetector.vlValue.get()) {
                    String s = String.join(",", this.useHacks);
                    Chat.print("[HackerDetector] §f" + this.player.getName().getString() + " §ffailed §c" + s);
                    HackerDetector.hackers.add(this.player.getName().getString());
                    if (HackerDetector.notifyValue.get()) {
                        HUD.addNotification("", this.player.getName().getString() + " might use hack (" + s + ")", HUD.NotifyType.WARNING, 2000);
                    }

                    this.vl = 0;
                }
            }
        }
    }
}
