package com.send.xpower.events;

import com.mojang.blaze3d.vertex.PoseStack;
import com.send.xpower.events.event.Event;

public class Render3DEvent extends Event {
    private final PoseStack poseStack;
    private final float partialTicks;

    public Render3DEvent(PoseStack poseStack, float partialTicks) {
        this.poseStack = poseStack;
        this.partialTicks = partialTicks;
    }

    public PoseStack getPoseStack() {
        return this.poseStack;
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }
}
