package com.send.xpower.modules;

import com.send.xpower.api.FriendManager;
import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.Render3DEvent;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.utils.EntityUtils;
import com.send.xpower.utils.RenderUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

import java.awt.*;

public class ESP extends Module {
    public static final IntValue red = new IntValue("Red", 255, 0, 255);
    public static final IntValue green = new IntValue("Green", 255, 0, 255);
    public static final IntValue blue = new IntValue("Blue", 255, 0, 255);
    public static final IntValue alpha = new IntValue("Alpha", 72, 0, 255);
    public static final IntValue ItemRed = new IntValue("ItemRed", 0, 0, 255);
    public static final IntValue ItemGreen = new IntValue("ItemGreen", 0, 0, 255);
    public static final IntValue ItemBlue = new IntValue("ItemBlue", 0, 0, 255);
    public static final IntValue ItemAlpha = new IntValue("ItemAlpha", 72, 0, 255);
    public static final IntValue TeamsRed = new IntValue("TeamsRed", 0, 0, 255);
    public static final IntValue TeamsGreen = new IntValue("TeamsGreen", 0, 0, 255);
    public static final IntValue TeamsBlue = new IntValue("TeamsBlue", 255, 0, 255);
    public static final IntValue TeamsAlpha = new IntValue("TeamsAlpha", 72, 0, 255);
    public static final IntValue FriendRed = new IntValue("FriendRed", 0, 0, 255);
    public static final IntValue FriendGreen = new IntValue("FriendGreen", 255, 0, 255);
    public static final IntValue FriendBlue = new IntValue("FriendBlue", 0, 0, 255);
    public static final IntValue FriendAlpha = new IntValue("FriendAlpha", 72, 0, 255);
    private final BoolValue ItemESP = new BoolValue("ItemESP", true);
    private final BoolValue TeamsESP = new BoolValue("TeamsESP", true);
    private final BoolValue FriendESP = new BoolValue("FriendESP", true);

    public ESP() {
        super("ESP", Category.Render);
        this.addValue(red);
        this.addValue(green);
        this.addValue(blue);
        this.addValue(alpha);
        this.addValue(this.ItemESP);
        this.addValue(ItemRed);
        this.addValue(ItemGreen);
        this.addValue(ItemBlue);
        this.addValue(ItemAlpha);
        this.addValue(this.TeamsESP);
        this.addValue(TeamsRed);
        this.addValue(TeamsGreen);
        this.addValue(TeamsBlue);
        this.addValue(TeamsAlpha);
        this.addValue(this.FriendESP);
        this.addValue(FriendRed);
        this.addValue(FriendGreen);
        this.addValue(FriendBlue);
        this.addValue(FriendAlpha);
    }

    @EventTarget
    private void onRender3D(Render3DEvent event) {
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity != mc.player && !EntityUtils.isCorpse(entity) && EntityUtils.isTargetTypeValid(entity, true, false, false)) {
                Color color;
                if (EntityUtils.isBeingAttacked(entity)) {
                    color = new Color(255, 0, 0, 128);
                } else if (this.TeamsESP.get() && Teams.isInYourTeam(entity)) {
                    color = new Color(TeamsRed.get(), TeamsGreen.get(), TeamsBlue.get(), TeamsAlpha.get());
                } else if (FriendManager.isFriend(entity.getName().getString()) && this.FriendESP.get()) {
                    color = new Color(FriendRed.get(), FriendGreen.get(), FriendBlue.get(), FriendAlpha.get());
                } else {
                    color = new Color(red.get(), green.get(), blue.get(), alpha.get());
                }

                RenderUtils.drawEntityBox(event.getPoseStack(), entity, color);
            }
        }

        for (Entity entity1 : mc.level.entitiesForRendering()) {
            Color color1;
            if (this.ItemESP.get() && entity1 instanceof ItemEntity) {
                color1 = new Color(ItemRed.get(), ItemGreen.get(), ItemBlue.get(), ItemAlpha.get());
            } else {
                color1 = new Color(0, 0, 0, 0);
            }

            RenderUtils.drawEntityBox(event.getPoseStack(), entity1, color1);
        }
    }
}
