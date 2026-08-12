package com.send.xpower.modules;

import com.send.xpower.api.FriendManager;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.AttackEvent;
import com.send.xpower.events.UpdateEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.utils.EntityUtils;
import com.send.xpower.utils.OldNaming;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;

import java.util.Random;

public class KillChat extends Module {
    private final BoolValue Lmsg = new BoolValue("LMsg", true);
    private final BoolValue Sound = new BoolValue("Sound", true);
    private final Random random = new Random();
    private final String[] messages = new String[]{
            "@年度服务器获奖者: %s",
            "@不是吧，%s怎么还在开宝马",
            "@%s用的PVP客户端是外机，我已经把你ban了",
            "@%s 正在IRC当内鬼",
            "@由于强制疾跑更新后存断疾跑的问题，如果您遇到了请再次按下W以恢复疾跑，或者手动按下疾跑键，我们会在周一客户端更新后修复此问题",
            "@我去%s开鸡了",
            "@%s 你无法申诉",
            "@%s 因为申诉所以赠送30天封禁",
            "@%s 别打我，联合打桂",
            "@%s 科技改变生活",
            "@%s 承认吉吉岛优秀就这么难吗？",
            "@我们两千名 %s 可不是开玩笑的。",
            "@重生之我觉醒了击杀 %s 系统。",
            "@%s 手下2000名员工正在举报我",
            "@大家好我是秋除，喜欢我的退群就拉黑造谣吗[龇牙]",
            "@大家好呀我是凌琳，我喜欢魔怔别人还造谣别人魔怔，为了防止别人反驳我我通常把他拉黑+踢出，你也喜欢吗[龇牙]",
            "@大家好呀我是凌琳，其实我家住在徐州，但是因为我是北方人我就玉玉，所以我对外都说我是苏州人，这样我就是南方人我就很自豪[龇牙]",
            "@%s 不是福瑞怎么你了",
            "@%s 你已被移出群聊"
    };
    Entity target;
    private int kill;


    public KillChat() {
        super("KillChat", Category.Misc);
        this.addValue(this.Lmsg);
        this.addValue(this.Sound);
    }

    @EventTarget
    private void onAttack(AttackEvent event) {
        if (!EntityUtils.isCorpse(this.target)) {
            this.target = event.getTarget();
        }
    }

    @EventTarget
    private void onUpdate(UpdateEvent event) {
        if (this.target != null
                && mc.player != null
                && !FriendManager.isFriend(this.target.getName().getString())) {
            if (EntityUtils.isCorpse(this.target)) {
                this.kill++;
                if (this.Lmsg.get()) {
                    mc.player
                            .connection
                            .send(
                                    OldNaming.C01PacketChatMessage(String.format(this.messages[this.random.nextInt(this.messages.length)], this.target.getName().getString()))
                            );
                }

                if (this.Sound.get()) {
                    XPowerClient.soundManager.asakaSound.playSound();
                }

                LightningBolt lightningbolt = new LightningBolt(EntityType.LIGHTNING_BOLT, mc.level);
                lightningbolt.moveTo(this.target.position());
                mc.level.addFreshEntity(lightningbolt);
                mc.level
                        .playSound(
                                mc.player, this.target.getX(), this.target.getY(), this.target.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.NEUTRAL, 1.0F, 1.0F
                        );
                mc.level
                        .playSound(
                                mc.player, this.target.getX(), this.target.getY(), this.target.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.NEUTRAL, 1.0F, 1.0F
                        );
                HUD.addNotification("Kill " + this.kill + " Player", "Kill " + this.target.getName().getString(), HUD.NotifyType.SUCCESS, 1000);
                this.target = null;
            }
        }
    }
}
