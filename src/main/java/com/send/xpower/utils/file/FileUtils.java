package com.send.xpower.utils.file;

import com.send.xpower.api.lite.Chat;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public class FileUtils {
    private static volatile String appdata = null;

    public static String getAppDataDir() {
        if (appdata == null) {
            String s = System.getProperty("user.home");
            String s1 = System.getProperty("os.name").toLowerCase(Locale.ENGLISH);
            if (s1.contains("win")) {
                appdata = s + File.separator + "AppData" + File.separator + "Roaming";
            } else if (s1.contains("mac")) {
                appdata = s + File.separator + "Library" + File.separator + "Application Support";
            } else if (!s1.contains("nix") && !s1.contains("nux") && !s1.contains("aix")) {
                appdata = s;
            } else {
                appdata = s + File.separator + ".config";
            }
        }

        return appdata;
    }

    public static void unpackFile(File file, String name) {
        try (InputStream inputstream = FileUtils.class.getClassLoader().getResourceAsStream(name)) {
            if (inputstream != null) {
                Files.copy(inputstream, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception exception) {
            Chat.LOGGER.error("File Error: {}", name, exception);
        }
    }
}
