package com.send.xpower.modules;

import com.send.xpower.api.module.Category;
import com.send.xpower.api.module.Module;
import com.send.xpower.events.value.BoolValue;

public class ClientSetting extends Module {
    public final BoolValue SaveConfigOpenFile = new BoolValue("SaveConfigOpenFile", false);

    public ClientSetting() {
        super("ClientSetting", Category.Client);
        this.addValue(this.SaveConfigOpenFile);
    }
}
