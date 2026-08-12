package com.send.xpower.utils.sound;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.utils.MinecraftInstance;
import com.send.xpower.utils.file.FileUtils;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;

public class SoundManager {
    public SoundPlayer enableSound;
    public SoundPlayer disableSound;
    public SoundPlayer enableSound2;
    public SoundPlayer disableSound2;
    public SoundPlayer asakaSound;
    public SoundPlayer ircmessage;
    public SoundPlayer ircleft;
    public SoundPlayer ircjoin;
    public SoundPlayer ircnotice;

    public void loadSounds() {
        long i = System.currentTimeMillis();
        Chat.LOGGER.info("Loading Sounds...");
        this.enableSound = this.loadSound("module", "enable.wav");
        this.disableSound = this.loadSound("module", "disable.wav");
        this.enableSound2 = this.loadSound("module", "enable2.wav");
        this.disableSound2 = this.loadSound("module", "disable2.wav");
        this.ircmessage = this.loadSound("irc", "ircmessage.wav");
        this.ircleft = this.loadSound("irc", "ircleft.wav");
        this.ircjoin = this.loadSound("irc", "ircjoin.wav");
        this.ircnotice = this.loadSound("irc", "ircnotice.wav");
        this.asakaSound = this.loadSound("other", "asaka.wav");
        Chat.LOGGER.info("Loading Sounds ({}ms)", System.currentTimeMillis() - i);
    }

    private SoundPlayer loadSound(String category, String soundFileName) {
        File file1 = new File(MinecraftInstance.XPowerClient.fileManager.soundsDir, soundFileName);
        if (!file1.exists()) {
            FileUtils.unpackFile(file1, "assets/minecraft/xpowerclient/sounds/" + category + "/" + soundFileName);
        }

        return new SoundPlayer(file1);
    }

    public static class SoundPlayer {
        private final File file;

        public SoundPlayer(File file) {
            this.file = file;
        }

        public void playSound() {
            try {
                Clip clip = AudioSystem.getClip();
                AudioInputStream audioinputstream = AudioSystem.getAudioInputStream(this.file);
                clip.open(audioinputstream);
                clip.start();
            } catch (Exception exception) {
                Chat.LOGGER.error("Error playing sound {}: {}", this.file.getName(), exception.getMessage());
            }
        }
    }
}
