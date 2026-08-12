package com.send.xpower.modules;

import com.send.xpower.api.FriendManager;
import com.send.xpower.api.lite.Chat;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.PacketEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.utils.EffectsUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;

public class AutoPlay extends Module {
    private static final Set<Player> flaggedEntity = new HashSet<>();
    private static final Set<Player> flaggedEntity2 = new HashSet<>();
    public static int GG = 0;
    public static int Start = 0;
    public static boolean game = false;
    public final BoolValue fakeServer = new BoolValue("FakeServer", false);
    public final BoolValue fakeNameValue = new BoolValue("FakeName", false);
    public final BoolValue EffectsValue = new BoolValue("Effects", false);

    public AutoPlay() {
        super("AutoPlay", Category.Client);
        this.addValue(this.fakeServer);
        this.addValue(this.fakeNameValue);
        this.addValue(this.EffectsValue);
    }

    @EventTarget
    private void onPacket(PacketEvent event) {
        Packet<?> packet = event.getPacket();

        // 修改1: ClientboundChatPacket -> ClientboundSystemChatPacket
        if (packet instanceof ClientboundSystemChatPacket) {
            String message = ((ClientboundSystemChatPacket) packet).content().getString();
            if ((message.contains("战斗开始，决出胜者吧！") || message.contains("游戏准备开始...")) && !game) {
                game = true;
                ++Start;
                HUD.addNotification(this.name, "游戏开始!", HUD.NotifyType.INFO, 5000);
            }
            if (message.contains("恭喜你获得胜利!") && game) {
                game = false;
                ++GG;
                HUD.addNotification(this.name, "游戏结束!", HUD.NotifyType.SUCCESS, 5000);
            }
        }

        if (packet instanceof ClientboundSetTitleTextPacket) {
            ClientboundSetTitleTextPacket titlepacket = (ClientboundSetTitleTextPacket) packet;
            String title = titlepacket.getText().getString();
            if ((title.contains("开始!") || title.contains("游戏开始")) && !game) {
                game = true;
                ++Start;
                HUD.addNotification(this.name, "游戏开始!", HUD.NotifyType.INFO, 5000);
            }
            if ((title.contains("胜利") || title.contains("恭喜!") || title.contains("恭喜你赢下了比赛!") || title.contains("VICTORY!")) && game) {
                game = false;
                ++GG;
                HUD.addNotification(this.name, "游戏结束!", HUD.NotifyType.SUCCESS, 5000);
            }
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (this.EffectsValue.get()) {
            if (mc.level == null) {
                return;
            }

            for (Player player : mc.level.players()) {
                if (player != mc.player) {
                    if (this.checkHoldingItem(player, EffectsUtil::isHoldingGodAxe)) {
                        this.flagPlayer(player, "God Axe");
                    } else if (this.checkHoldingItem(player, EffectsUtil::isHoldingAxe)) {
                        this.flagPlayer(player, "Sharpness 5+");
                    } else if (this.checkHoldingItem(player, EffectsUtil::isHoldingEnchantedGoldenApple)) {
                        this.flagEffect(player, "Enchanted Golden Apple");
                    } else if (this.checkHoldingItem(player, EffectsUtil::isKBPlusBool)) {
                        this.flagPlayer(player, "Knockback 3");
                    } else if (EffectsUtil.isRegen(player) > 0) {
                        this.flagEffect(player, "Regeneration");
                    } else if (EffectsUtil.isStrength(player) > 0) {
                        this.flagEffect(player, "Strength");
                    } else if (EffectsUtil.isSpeed(player) > 0) {
                        this.flagEffect(player, "Speed");
                    } else if (EffectsUtil.isJump(player) > 0) {
                        this.flagEffect(player, "Jump Boost");
                    } else if (EffectsUtil.isVanish(player) > 0) {
                        this.flagEffect(player, "Invisibility");
                    } else if (EffectsUtil.isResistance(player) > 0) {
                        this.flagEffect(player, "Resistance Boost");
                    }
                }
            }
        }
    }

    private boolean checkHoldingItem(Player player, ItemPredicate predicate) {
        return predicate.test(player);
    }

    private void flagPlayer(Player player, String message) {
        if (!flaggedEntity.contains(player)) {
            flaggedEntity.add(player);
            this.notifyPlayer(player, message);
        }
    }

    private void flagEffect(Player player, String message) {
        if (!flaggedEntity2.contains(player)) {
            flaggedEntity2.add(player);
            this.notifyPlayer(player, message);
        }
    }

    private void notifyPlayer(Player player, String message) {
        String s = player.getName().getString();
        if (FriendManager.isFriend(s)) {
            HUD.addNotification("Effect Check", s + " has " + message, HUD.NotifyType.SUCCESS, 5000);
            Chat.print("[" + "XPowerClient" + "] §bYour friend §e" + s + " §bhas §e" + message);
        } else {
            HUD.addNotification("Effect Check", s + " has " + message, HUD.NotifyType.ERROR, 5000);
            Chat.print("[" + "XPowerClient" + "] §cLoser §f" + s + " §cis a §f" + message + " §cplayer");
        }
    }

    @Override
    public String getTag() {
        return "Game " + Start + "/" + GG;
    }

    @FunctionalInterface
    private interface ItemPredicate {
        boolean test(Player var1);
    }
}