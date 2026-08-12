package com.send.xpower.modules;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.WorldEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.timer.MSTimer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class AntiBot extends Module {
    public static final List<String> botName = new CopyOnWriteArrayList<>();
    private final BoolValue HeypixelCombat = new BoolValue("HeypixelCombat", true);
    private final BoolValue HeypixelNewBot = new BoolValue("HeypixelNewBot", true);
    private final BoolValue HeypixelNewCombat = new BoolValue("HeypixelNewCombat", true);
    private final BoolValue HeypixelStaff = new BoolValue("HeypixelStaff", true);
    private final BoolValue HeypixelNPC = new BoolValue("HeypixelNPC", false);
    private final BoolValue HytDeadPlayer = new BoolValue("HytDeadPlayer", false);
    private final BoolValue livingTimeValue = new BoolValue("LivingTime", false);
    private final IntValue livingTimeTicksValue = new IntValue("LivingTimeTicks", 40, 1, 200);
    private final BoolValue ChatDeBug = new BoolValue("ChatDeBug", true);
    private final MSTimer timer = new MSTimer();
    boolean isStaff = false;

    public AntiBot() {
        super("AntiBot", Category.Client);
        this.addValue(this.HeypixelCombat);
        this.addValue(this.HeypixelNewBot);
        this.addValue(this.HeypixelNewCombat);
        this.addValue(this.HeypixelStaff);
        this.addValue(this.HeypixelNPC);
        this.addValue(this.HytDeadPlayer);
        this.addValue(this.livingTimeValue);
        this.addValue(this.livingTimeTicksValue);
        this.addValue(this.ChatDeBug);
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (mc.player != null && mc.level != null) {
            if (this.HeypixelCombat.get()) {
                Map<String, Integer> map = new HashMap<>();

                for (PlayerInfo playerinfo : mc.player.connection.getOnlinePlayers()) {
                    String s = playerinfo.getProfile().getName();
                    map.put(s, map.getOrDefault(s, 0) + 1);
                }

                for (String s2 : map.keySet()) {
                    if (map.get(s2) > 1 && !botName.contains(s2)) {
                        botName.add(s2);
                        HUD.addNotification("AntiBot", "Check a Combat Bot! (BotName :" + s2 + ")", HUD.NotifyType.WARNING, 10000);
                        if (this.ChatDeBug.get()) {
                            Chat.print("Check a Combat Bot! (BotName :" + s2 + ")");
                        }
                    }
                }

                botName.removeIf(name -> !map.containsKey(name) || map.get(name) == 1);
            }

            if (this.HeypixelNewBot.get() && AutoPlay.game) {
                for (PlayerInfo playerinfo1 : mc.player.connection.getOnlinePlayers()) {
                    String s3 = playerinfo1.getProfile().getName();
                    if (!s3.matches(".*队 | " + s3) && !botName.contains(s3)) {
                        botName.add(s3);
                        HUD.addNotification("AntiBot", "Check a New Bot! (BotName :" + s3 + ")", HUD.NotifyType.WARNING, 10000);
                        if (this.ChatDeBug.get()) {
                            Chat.print("Check a New Bot! (BotName :" + s3 + ")");
                        }
                    }
                }
            }

            if (this.HeypixelStaff.get()) {
                String[] astring = new String[]{"绿豆乃SAMA", "nightbary", "体贴的炼金术雀", "StarNO1", "妖猫", "小妖猫", "妖猫的PC号", "小H修bug", "xiaotufei", "元宵", "CuteGirlQlQl", "彩笔", "布吉岛打工仔", "元宵的测试号", "抑郁的元宵", "元宵睡不醒", "抖音丶小匪", "练书法的苦力怕", "KiKiAman", "元宵睡不醒", "WS故", "彩笔qwq", "管理员-1", "管理员-2", "管理员-3", "管理员-4", "管理员-5", "管理员-6", "管理员-7", "管理员-8", "管理员-9", "管理员-10", "天使", "艾米丽", "可比不来嗯忑", "鸡你太美", "神伦子", "马哥乐"};

                List<String> list1 = new CopyOnWriteArrayList<>();

                for (PlayerInfo playerinfo2 : mc.player.connection.getOnlinePlayers()) {
                    list1.add(playerinfo2.getProfile().getName());
                }

                for (String s1 : astring) {
                    if (list1.contains(s1) && !this.isStaff) {
                        this.isStaff = true;
                        HUD.addNotification("AntiBot", "Check a Staff Bot! (BotName :" + s1 + ")", HUD.NotifyType.WARNING, 10000);
                        if (this.ChatDeBug.get()) {
                            Chat.print("Check a Staff Bot! (BotName :" + s1 + ")");
                        }
                    }
                }
            }

            if (this.HeypixelNPC.get()) {
                for (Player player1 : mc.level.players()) {
                    String s4 = player1.getName().getString();
                    if (s4.startsWith("CIT-")) {
                        botName.add(s4);
                    }
                }
            }

            if (this.HeypixelNewCombat.get()) {
                for (Player player2 : mc.level.players()) {
                    String s5 = player2.getName().getString();
                    if (botName.contains(s5)) {
                        return;
                    }

                    if (player2.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                            && player2.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
                            && player2.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
                            && player2.getItemBySlot(EquipmentSlot.FEET).isEmpty()
                            && player2.hasEffect(MobEffects.INVISIBILITY)) {
                        botName.add(s5);
                        HUD.addNotification("AntiBot", "Check a NewCombat Bot! (BotName :" + s5 + ")", HUD.NotifyType.WARNING, 10000);
                        if (this.ChatDeBug.get()) {
                            Chat.print("Check a NewCombat Bot! (BotName :" + s5 + ")");
                        }
                    }

                    if (player2.getItemBySlot(EquipmentSlot.HEAD).getItem() == Items.GOLDEN_HELMET || player2.getItemBySlot(EquipmentSlot.CHEST).getItem() == Items.GOLDEN_CHESTPLATE) {
                        botName.add(s5);
                        HUD.addNotification("AntiBot", "Check a NewCombat Bot! (BotName :" + s5 + ")", HUD.NotifyType.WARNING, 10000);
                        if (this.ChatDeBug.get()) {
                            Chat.print("Check a NewCombat Bot! (BotName :" + s5 + ")");
                        }
                    }
                }
            }

            if (this.HytDeadPlayer.get()) {
                List<String> list = new ArrayList<>();

                for (Player player4 : mc.level.players()) {
                    if (player4.isSleeping() || player4.getEyeHeight() <= 0.5F || player4.tickCount < 25) {
                        list.add(player4.getName().getString());
                    }
                }

                botName.addAll(list);
                List<String> list2 = new ArrayList<>();

                for (String s6 : botName) {
                    boolean flag = false;

                    for (Player player : mc.level.players()) {
                        if (player.getName().getString().equals(s6)
                                && (player.isSleeping() || player.getEyeHeight() <= 0.5F || player.tickCount < this.livingTimeTicksValue.get())) {
                            flag = true;
                            break;
                        }
                    }

                    if (!flag) {
                        list2.add(s6);
                    }
                }

                botName.removeAll(list2);
            }

            if (this.livingTimeValue.get()) {
                for (Player player3 : mc.level.players()) {
                    if (player3.tickCount < this.livingTimeTicksValue.get()) {
                        if (!botName.contains(player3.getName().getString())) {
                            botName.add(player3.getName().getString());
                        }
                    } else {
                        botName.remove(player3.getName().getString());
                    }
                }
            }

            if (this.isStaff && this.timer.hasTimePassed(30000L)) {
                this.isStaff = false;
                this.timer.reset();
            }
        }
    }

    @EventTarget
    private void onWorld(WorldEvent event) {
        this.isStaff = false;
    }
}
