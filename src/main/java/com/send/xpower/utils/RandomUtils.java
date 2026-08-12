package com.send.xpower.utils;

public class RandomUtils {
    public static float nextFloat(float startInclusive, float endInclusive) {
        return startInclusive != endInclusive && !(endInclusive - startInclusive <= 0.0F)
                ? (float) ((double) startInclusive + (double) (endInclusive - startInclusive) * Math.random())
                : startInclusive;
    }

    public static int nextInt(int startInclusive, int endInclusive) {
        return startInclusive != endInclusive && !((float) (endInclusive - startInclusive) <= 0.0F)
                ? (int) ((double) startInclusive + (double) (endInclusive - startInclusive) * Math.random())
                : startInclusive;
    }

    public static double nextDouble(double startInclusive, double endInclusive) {
        return startInclusive != endInclusive && !(endInclusive - startInclusive <= 0.0)
                ? startInclusive + (endInclusive - startInclusive) * Math.random()
                : startInclusive;
    }
}
