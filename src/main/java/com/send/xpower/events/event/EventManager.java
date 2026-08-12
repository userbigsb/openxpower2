package com.send.xpower.events.event;

import com.send.xpower.api.lite.Chat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class EventManager {
    private final Map<Class<? extends Event>, ConcurrentLinkedQueue<EventHook>> registry = new ConcurrentHashMap<>();
    private final Map<Method, MethodHandle> methodHandleCache = new ConcurrentHashMap<>();

    public void registerEvent() {
    }

    public void register(EventInterface eventInterface) {
        Lookup lookup = MethodHandles.lookup();

        for (Method method : eventInterface.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(EventTarget.class) && method.getParameterCount() == 1 && Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                Class<? extends Event> oclass = method.getParameterTypes()[0].asSubclass(Event.class);
                EventTarget eventtarget = method.getAnnotation(EventTarget.class);
                this.registry.computeIfAbsent(oclass, k -> new ConcurrentLinkedQueue<>()).add(new EventHook(eventInterface, method, eventtarget));
                method.setAccessible(true);

                try {
                    MethodHandle methodhandle = lookup.unreflect(method);
                    this.methodHandleCache.put(method, methodhandle);
                } catch (IllegalAccessException illegalaccessexception) {
                    Chat.LOGGER.warn("Could not create MethodHandle for method: {}", method.getName(), illegalaccessexception);
                }
            }
        }
    }

    public void unregister(EventInterface listenable) {
        this.registry.forEach((key, targets) -> targets.removeIf(eventHook -> eventHook.getEventInterface() == listenable));
    }

    public void callEvent(Event event) {
        ConcurrentLinkedQueue<EventHook> concurrentlinkedqueue = this.registry.get(event.getClass());
        if (concurrentlinkedqueue != null && !concurrentlinkedqueue.isEmpty()) {
            concurrentlinkedqueue.forEach(eventHook -> {
                try {
                    if (eventHook.getEventInterface().handleEvents() || eventHook.isIgnoreCondition()) {
                        MethodHandle methodhandle = this.methodHandleCache.get(eventHook.getMethod());
                        if (methodhandle != null) {
                            methodhandle.invoke((EventInterface) eventHook.getEventInterface(), (Event) event);
                        } else {
                            eventHook.getMethod().invoke(eventHook.getEventInterface(), event);
                        }
                    }
                } catch (Throwable throwable) {
                    Chat.LOGGER.error("Error invoking events method: {}", eventHook.getMethod().getName(), throwable);
                }
            });
        }
    }
}
