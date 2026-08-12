package com.send.xpower.render.fonts;

import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.file.FileUtils;

import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Fonts extends MinecraftInstance {
    public static final FontRenderer minecraftFont = new FontRenderer(new Font("default", 0, 18), 0, 256);
    private static final Map<String, Font> fontCache = new HashMap<>();
    public static FontRenderer productSans14;
    public static FontRenderer productSans18;
    public static FontRenderer productSans20;
    public static FontRenderer font13;
    public static FontRenderer font15;
    public static FontRenderer font18;
    public static FontRenderer font20;
    public static FontRenderer boldFont8;
    public static FontRenderer boldFont15;
    public static FontRenderer boldFont18;
    public static FontRenderer boldFont20;
    public static FontRenderer boldFont40;
    public static FontRenderer boldFont90;

    private static FontRenderer getFont(String fontName, int size) {
        Font font;
        try {
            if (fontCache.containsKey(fontName)) {
                font = fontCache.get(fontName).deriveFont(0, (float) size);
            } else {
                File file1 = new File(XPowerClient.fileManager.fontDir, fontName);
                if (!file1.exists()) {
                    FileUtils.unpackFile(file1, "assets/minecraft/xpowerclient/fonts/" + fontName);
                }

                Font font1 = Font.createFont(0, file1);
                font1 = font1.deriveFont(0, (float) size);
                font = font1;
                fontCache.put(fontName, font1);
            }
        } catch (Exception exception) {
            font = new Font("default", 0, size);
        }

        return new FontRenderer(font, 0, 256);
    }

    public void loadFonts() {
        long i = System.currentTimeMillis();
        System.out.println("Loading Fonts...");
        font13 = getFont("sf.ttf", 13);
        font15 = getFont("sf.ttf", 15);
        font18 = getFont("sf.ttf", 18);
        font20 = getFont("sf.ttf", 20);
        boldFont8 = getFont("bold.ttf", 8);
        boldFont15 = getFont("bold.ttf", 15);
        boldFont18 = getFont("bold.ttf", 18);
        boldFont20 = getFont("bold.ttf", 20);
        boldFont40 = getFont("bold.ttf", 40);
        boldFont90 = getFont("bold.ttf", 90);
        productSans14 = getFont("product-sans.ttf", 14);
        productSans18 = getFont("product-sans.ttf", 18);
        productSans20 = getFont("product-sans.ttf", 20);
        System.out.println("Loaded Fonts (" + (System.currentTimeMillis() - i) + "ms)");
    }
}
