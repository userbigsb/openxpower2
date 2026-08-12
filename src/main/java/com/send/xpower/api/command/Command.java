package com.send.xpower.api.command;

import com.send.xpower.utils.MinecraftInstance;

public abstract class Command extends MinecraftInstance {
    private final String[] names;
    private final String description;

    protected Command(String description, String... names) {
        this.names = names;
        this.description = description;
    }

    public String[] getNames() {
        return this.names;
    }

    public String getDescription() {
        return this.description;
    }

    public abstract void execute(String[] var1);
}
