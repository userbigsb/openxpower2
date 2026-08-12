package com.send.xpower.commands;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.send.xpower.api.command.Command;
import com.send.xpower.api.lite.Chat;

import javax.sound.sampled.*;
import javax.sound.sampled.FloatControl.Type;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class MusicCommand extends Command {
    public final File JSON_FILE_PATH = new File(XPowerClient.fileManager.dir, "music.json");
    private final Gson gson;
    private List<MusicTrack> musicTracks;
    private SoundPlayer soundPlayer;
    private float globalVolume = 0.35F;
    private boolean loopCurrentTrack = true;

    public MusicCommand() {
        super("Play Music (Only the following formats are supported: .WAV .AIFF .AU)", "music", "m");
        this.gson = new Gson();
        this.musicTracks = this.loadMusicTracks();
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 2) {
            Chat.print("Usage: music <add/remove/list/play/stop/volume/loop> (!) Only the following formats are supported: .WAV .AIFF .AU");
        } else {
            String s = args[1].toLowerCase();
            switch (s) {
                case "add":
                    if (args.length < 3) {
                        Chat.print("Usage: music add <full_path>");
                    } else {
                        File file1 = new File(args[2]);
                        if (file1.exists()) {
                            if (this.musicTracks == null) {
                                this.musicTracks = new ArrayList<>();
                            }

                            this.musicTracks.add(new MusicTrack(this.musicTracks.size(), file1.getAbsolutePath(), this.globalVolume));
                            this.saveMusicTracks();
                            Chat.print("Added music: " + file1.getName() + " at index " + (this.musicTracks.size() - 1));
                        } else {
                            Chat.print("File does not exist: " + args[2]);
                        }
                    }
                    break;
                case "remove":
                    if (args.length < 3) {
                        Chat.print("Usage: music remove <index>");
                    } else {
                        try {
                            int k = Integer.parseInt(args[2]);
                            if (k >= 0 && k < this.musicTracks.size()) {
                                MusicTrack musiccommand$musictrack2 = this.musicTracks.remove(k);
                                this.saveMusicTracks();
                                Chat.print("Removed music: " + musiccommand$musictrack2.path + " from index " + k);
                            } else {
                                Chat.print("Invalid index: " + k);
                            }
                        } catch (NumberFormatException numberformatexception2) {
                            Chat.print("Invalid index: " + args[2]);
                        }
                    }
                    break;
                case "list":
                    if (this.musicTracks.isEmpty()) {
                        Chat.print("No music tracks available.");
                        return;
                    }

                    Chat.print("Available music tracks:");

                    for (MusicTrack musiccommand$musictrack1 : this.musicTracks) {
                        Chat.print(
                                "[" + musiccommand$musictrack1.index + "] " + new File(musiccommand$musictrack1.path).getName() + " - " + musiccommand$musictrack1.path
                        );
                    }
                    break;
                case "play":
                    if (args.length < 3) {
                        Chat.print("Usage: music play <index>");
                    } else {
                        try {
                            int j = Integer.parseInt(args[2]);
                            if (j >= 0 && j < this.musicTracks.size()) {
                                MusicTrack musiccommand$musictrack = this.musicTracks.get(j);
                                this.soundPlayer = new SoundPlayer(new File(musiccommand$musictrack.path));
                                this.soundPlayer.playSound();
                                Chat.print("Playing music: " + new File(musiccommand$musictrack.path).getName());
                            } else {
                                Chat.print("Invalid index: " + j);
                            }
                        } catch (NumberFormatException numberformatexception1) {
                            Chat.print("Invalid index: " + args[2]);
                        }
                    }
                    break;
                case "stop":
                    if (this.soundPlayer != null) {
                        this.soundPlayer.stopSound();
                        Chat.print("Music stopped.");
                    } else {
                        Chat.print("No music is currently playing.");
                    }
                    break;
                case "volume":
                    if (args.length < 3) {
                        Chat.print("Usage: music volume <0-100>");
                    } else {
                        try {
                            int i = Integer.parseInt(args[2]);
                            if (i >= 0 && i <= 100) {
                                this.globalVolume = (float) i / 100.0F;
                                if (this.soundPlayer != null) {
                                    this.soundPlayer.setVolume(this.globalVolume);
                                }

                                Chat.print("Global volume set to: " + i);
                            } else {
                                Chat.print("Volume must be between 0 and 100.");
                            }
                        } catch (NumberFormatException numberformatexception) {
                            Chat.print("Invalid volume value: " + args[2]);
                        }
                    }
                    break;
                case "loop":
                    this.loopCurrentTrack = !this.loopCurrentTrack;
                    Chat.print("Looping is now " + (this.loopCurrentTrack ? "enabled" : "disabled") + ".");
                    break;
                default:
                    Chat.print("Unknown command: " + args[1]);
            }
        }
    }

    private void saveMusicTracks() {
        List<MusicTrack> list = new ArrayList<>();

        for (MusicTrack musiccommand$musictrack : this.musicTracks) {
            list.add(new MusicTrack(musiccommand$musictrack.index, musiccommand$musictrack.path, musiccommand$musictrack.volume));
        }

        try (Writer writer = new FileWriter(this.JSON_FILE_PATH)) {
            this.gson.toJson(list, writer);
        } catch (IOException ioexception) {
            Chat.print("Error saving music tracks: " + ioexception.getMessage());
        }
    }

    private List<MusicTrack> loadMusicTracks() {
        List<MusicTrack> list = new ArrayList<>();
        if (!this.JSON_FILE_PATH.exists()) {
            return list;
        } else {
            try (Reader reader = new FileReader(this.JSON_FILE_PATH)) {
                list = (List<MusicTrack>) this.gson.fromJson(reader, (new TypeToken<List<MusicTrack>>() {
                }).getType());
            } catch (IOException ioexception) {
                Chat.print("Error loading music tracks: " + ioexception.getMessage());
            } catch (JsonSyntaxException jsonsyntaxexception) {
                Chat.print("Error parsing music tracks JSON: " + jsonsyntaxexception.getMessage());
            }

            return list;
        }
    }

    private static class MusicTrack {
        int index;
        String path;
        float volume;

        MusicTrack(int index, String path, float volume) {
            this.index = index;
            this.path = path;
            this.volume = volume;
        }
    }

    public class SoundPlayer {
        private final File file;
        private Clip clip;
        private FloatControl volumeControl;

        public SoundPlayer(File file) {
            this.file = file;
        }

        public void playSound() {
            try {
                this.clip = AudioSystem.getClip();
                AudioInputStream audioinputstream = AudioSystem.getAudioInputStream(this.file);
                this.clip.open(audioinputstream);
                this.volumeControl = (FloatControl) this.clip.getControl(Type.MASTER_GAIN);
                this.setVolume(MusicCommand.this.globalVolume);
                this.clip.start();
                Chat.print("Starting playback for: " + this.file.getName());
                this.clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        if (MusicCommand.this.loopCurrentTrack) {
                            this.clip.setFramePosition(0);
                            this.clip.start();
                        } else {
                            this.clip.close();
                            Chat.print("Finished playing: " + this.file.getName());
                        }
                    }
                });
            } catch (Exception exception) {
                Chat.LOGGER.error("Error playing sound {}: {}", this.file.getName(), exception.getMessage());
            }
        }

        public void stopSound() {
            if (this.clip != null && this.clip.isRunning()) {
                this.clip.stop();
                this.clip.close();
                Chat.print("Music stopped.");
            }
        }

        public void setVolume(float volume) {
            if (this.volumeControl != null) {
                float f = (float) (20.0 * Math.log10(volume <= 0.0F ? 1.0E-4 : (double) volume));
                this.volumeControl.setValue(f);
                Chat.print("Volume set to: " + volume);
            }
        }
    }
}
