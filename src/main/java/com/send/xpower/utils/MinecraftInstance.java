package com.send.xpower.utils;

import com.send.xpower.XPowerClient;
import net.minecraft.client.Minecraft;

public class MinecraftInstance {
    public static final Minecraft mc = Minecraft.getInstance();
    public static final XPowerClient XPowerClient = com.send.xpower.XPowerClient.Instance;
}
