package com.send.xpower.api.module;

import com.google.gson.JsonObject;
import com.send.xpower.events.event.EventInterface;
import com.send.xpower.events.value.BoolValue;
import com.send.xpower.events.value.FloatValue;
import com.send.xpower.events.value.IntValue;
import com.send.xpower.events.value.ListValue;
import com.send.xpower.modules.HUD;
import com.send.xpower.utils.MinecraftInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public abstract class Module extends MinecraftInstance implements EventInterface {
    protected final String name;
    protected final Category category;
    private final List<Object> values = new ArrayList<>();
    protected String tag;
    protected boolean state;
    private int key;

    public Module(String name, Category category, int key) {
        this.name = name;
        this.category = category;
        this.key = key;
    }

    public Module(String name, Category category) {
        this(name, category, 0);
    }

    public boolean getState() {
        return this.state;
    }

    public void setState(boolean state) {
        if (this.state != state) {
            this.state = state;
            if (state) {
                this.onEnabled();
                XPowerClient.eventManager.register(this);
            } else {
                this.onDisabler();
                XPowerClient.eventManager.unregister(this);
            }

            if (mc.level != null && mc.player != null) {
                String s = XPowerClient.moduleManager.getModule(HUD.class).SoundValue.get();
                switch (s) {
                    case "Minecraft":
                        mc.level.playSound(mc.player, mc.player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.MASTER, 1.0F, 1.0F);
                        break;
                    case "Liquidbounce":
                        if (state) {
                            XPowerClient.soundManager.enableSound.playSound();
                        } else {
                            XPowerClient.soundManager.disableSound.playSound();
                        }
                        break;
                    case "Liquidbounce2":
                        if (state) {
                            XPowerClient.soundManager.enableSound2.playSound();
                        } else {
                            XPowerClient.soundManager.disableSound2.playSound();
                        }
                }
            }

            if (!XPowerClient.isStarting) {
                HUD.addNotification(state ? "Enabled" : "Disabled", this.getName(), state ? HUD.NotifyType.SUCCESS : HUD.NotifyType.INFO, 500);
                XPowerClient.fileManager.saveConfig(XPowerClient.fileManager.modulesConfig);
            }
        }
    }

    public String getName() {
        return this.name;
    }

    public String getTag() {
        return this.tag;
    }

    public int getKey() {
        return this.key;
    }

    public void setKeyBind(int key) {
        this.key = key;
    }

    public void onEnabled() {
    }

    public void onDisabler() {
    }

    public void toggle() {
        this.setState(!this.state);
    }

    public String getCategory() {
        return this.category.name();
    }

    public Collection<Object> getValues() {
        return this.values;
    }

    public void addValue(Object value) {
        this.values.add(value);
    }

    public JsonObject toJsonObject() {
        JsonObject jsonobject = new JsonObject();
        jsonobject.addProperty("State", this.getState());
        jsonobject.addProperty("KeyBind", this.getKey());
        JsonObject jsonobject1 = new JsonObject();

        for (Object object : this.values) {
            if (object instanceof BoolValue boolvalue) {
                jsonobject1.addProperty(boolvalue.getName(), boolvalue.get());
            } else if (object instanceof FloatValue floatvalue) {
                jsonobject1.addProperty(floatvalue.getName(), floatvalue.get());
            } else if (object instanceof IntValue intvalue) {
                jsonobject1.addProperty(intvalue.getName(), intvalue.get());
            } else if (object instanceof ListValue listvalue) {
                jsonobject1.addProperty(listvalue.getName(), listvalue.get());
            }
        }

        jsonobject.add("Values", jsonobject1);
        return jsonobject;
    }

    public void fromJsonObject(JsonObject jsonObject) {
        boolean flag = this.getState();
        int i = this.getKey();
        boolean flag1 = jsonObject.has("State") ? jsonObject.get("State").getAsBoolean() : flag;
        int j = jsonObject.has("KeyBind") ? jsonObject.get("KeyBind").getAsInt() : i;
        if (flag1 != flag) {
            this.setState(flag1);
        }

        if (j != i) {
            this.setKeyBind(j);
        }

        if (jsonObject.has("Values")) {
            JsonObject jsonobject = jsonObject.getAsJsonObject("Values");

            for (Object object : this.values) {
                if (object instanceof BoolValue) {
                    BoolValue boolvalue = (BoolValue) object;
                    boolean flag2 = boolvalue.get();
                    boolean flag3 = jsonobject.has(boolvalue.getName()) ? jsonobject.get(boolvalue.getName()).getAsBoolean() : flag2;
                    if (flag3 != flag2) {
                        boolvalue.set(flag3);
                    }
                } else if (object instanceof FloatValue) {
                    FloatValue floatvalue = (FloatValue) object;
                    float f = floatvalue.get();
                    float f1 = jsonobject.has(floatvalue.getName()) ? jsonobject.get(floatvalue.getName()).getAsFloat() : f;
                    if (f1 != f) {
                        floatvalue.set(f1);
                    }
                } else if (object instanceof IntValue) {
                    IntValue intvalue = (IntValue) object;
                    int k = intvalue.get();
                    int l = jsonobject.has(intvalue.getName()) ? jsonobject.get(intvalue.getName()).getAsInt() : k;
                    if (l != k) {
                        intvalue.set(l);
                    }
                } else if (object instanceof ListValue) {
                    ListValue listvalue = (ListValue) object;
                    String s = listvalue.get();
                    String s1 = jsonobject.has(listvalue.getName()) ? jsonobject.get(listvalue.getName()).getAsString() : s;
                    if (!s1.equals(s)) {
                        listvalue.set(s1);
                    }
                }
            }
        }
    }

    @Override
    public boolean handleEvents() {
        return true;
    }
}
