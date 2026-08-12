package com.send.xpower.events.value;

public class IntValue {
    private final String name;
    private final int min;
    private final int max;
    private int value;

    public IntValue(String name, int defaultValue, int min, int max) {
        this.name = name;
        this.value = defaultValue;
        this.min = min;
        this.max = max;
    }

    public int get() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }

    public void set(int value) {
        if (value >= this.min && value <= this.max) {
            this.value = value;
        }
    }

    public int getMin() {
        return this.min;
    }

    public int getMax() {
        return this.max;
    }
}
