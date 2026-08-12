package com.send.xpower.events.value;

public class ListValue {
    private final String name;
    private final String[] values;
    private String value;

    public ListValue(String name, String[] values, String defaultValue) {
        this.name = name;
        this.values = values;
        this.value = defaultValue;
    }

    public String get() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }

    public void set(String value) {
        if (this.contains(value)) {
            this.value = value;
        }
    }

    public boolean contains(String value) {
        for (String s : this.values) {
            if (s.equalsIgnoreCase(value)) {
                return true;
            }
        }

        return false;
    }

    public String[] getValues() {
        return this.values;
    }
}
