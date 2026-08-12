package com.send.xpower.api.file;

import com.send.xpower.utils.MinecraftInstance;

import java.io.File;
import java.io.IOException;

public abstract class FileConfig extends MinecraftInstance {
    private final File file;

    public FileConfig(File file) {
        this.file = file;
    }

    protected abstract void loadConfig() throws IOException;

    protected abstract void saveConfig() throws IOException;

    public void createConfig() throws IOException {
        this.file.createNewFile();
    }

    public boolean hasConfig() {
        return this.file.exists();
    }

    public File getFile() {
        return this.file;
    }
}
