package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.ListValue;
import net.minecraft.resources.ResourceLocation;

public class Cape extends Module {
    public final ListValue styleValue = new ListValue("Style", new String[]{"Bilibili", "Jiaran", "Staff"}, "STAFF");

    public Cape() {
        super("Cape", Category.Render);
        this.addValue(this.styleValue);
        this.setState(true);
    }

    public ResourceLocation getCapeLocation(String value) {
        return CapeStyle.valueOf(value.toUpperCase()).location;
    }

    @Override
    public String getTag() {
        return this.styleValue.get();
    }

    public static enum CapeStyle {
        BILIBILI(new ResourceLocation("xpowerclient/capes/bilibili.png")),
        JIARAN(new ResourceLocation("xpowerclient/capes/jiaran.png")),
        STAFF(new ResourceLocation("xpowerclient/capes/staff.png"));

        private final ResourceLocation location;

        private CapeStyle(ResourceLocation location) {
            this.location = location;
        }
    }
}
