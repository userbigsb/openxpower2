package com.send.xpower.events.value;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FloatValue {
    private final String name;
    private final float min;
    private final float max;
    private float value;

    public FloatValue(String name, float defaultValue, float min, float max) {
        this.name = name;
        this.value = this.roundToTwoDecimalPlaces(defaultValue);
        this.min = min;
        this.max = max;
    }

    public float get() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }

    public void set(float value) {
        value = this.roundToTwoDecimalPlaces(value);
        if (value >= this.min && value <= this.max) {
            this.value = value;
        }
    }

    public float getMin() {
        return this.min;
    }

    public float getMax() {
        return this.max;
    }

    private float roundToTwoDecimalPlaces(float value) {
        BigDecimal bigdecimal = new BigDecimal(Float.toString(value));
        bigdecimal = bigdecimal.setScale(2, RoundingMode.DOWN);
        return bigdecimal.floatValue();
    }
}
