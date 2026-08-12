package com.send.xpower.utils;

import java.util.Random;

public class StringUtils {
    public static String normalizeName(String name) {
        return name.replaceAll("\\s+", "").toLowerCase();
    }

    public static String generateRandomString(Random random, int length) {
        char[] achar = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".toCharArray();
        char[] achar1 = new char[length];

        for (int i = 0; i < length; i++) {
            achar1[i] = achar[random.nextInt(achar.length)];
        }

        return new String(achar1);
    }

    public static String getString(byte[] hashBytes) {
        StringBuilder stringbuilder = new StringBuilder();

        for (byte b0 : hashBytes) {
            stringbuilder.append(String.format("%02x", b0));
        }

        StringBuilder stringbuilder1 = new StringBuilder();

        for (char c0 : stringbuilder.toString().toCharArray()) {
            if (c0 == '9') {
                stringbuilder1.append('0');
            } else if (c0 == 'f') {
                stringbuilder1.append('a');
            } else if (c0 >= '0' && c0 <= '8') {
                stringbuilder1.append((char) (c0 + 1));
            } else if (c0 >= 'a' && c0 <= 'e') {
                stringbuilder1.append((char) (c0 + 1));
            } else {
                stringbuilder1.append(c0);
            }
        }

        return stringbuilder1.toString();
    }
}
