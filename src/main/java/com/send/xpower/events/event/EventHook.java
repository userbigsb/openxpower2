package com.send.xpower.events.event;

import java.lang.reflect.Method;

class EventHook {
    private final EventInterface eventInterface;
    private final Method method;
    private final boolean ignoreCondition;

    public EventHook(EventInterface eventInterface, Method method, EventTarget eventTarget) {
        this.eventInterface = eventInterface;
        this.method = method;
        this.ignoreCondition = eventTarget.ignoreCondition();
        if (!method.canAccess(eventInterface)) {
            this.method.setAccessible(true);
        }
    }

    public EventInterface getEventInterface() {
        return this.eventInterface;
    }

    public Method getMethod() {
        return this.method;
    }

    public boolean isIgnoreCondition() {
        return this.ignoreCondition;
    }
}
