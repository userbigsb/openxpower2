package com.send.xpower.events.value;

public class BoolValue {
    private final String name;
    private boolean value;

    public BoolValue(String name, boolean defaultValue) {
        this.name = name;
        this.value = defaultValue;
    }

    public boolean get() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }

    public void set(boolean value) {
        this.value = value;
    }
}
