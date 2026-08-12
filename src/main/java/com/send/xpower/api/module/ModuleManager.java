package com.send.xpower.api.module;

import com.send.xpower.api.lite.Chat;
import com.send.xpower.events.KeyEvent;
import com.send.xpower.events.event.EventInterface;
import com.send.xpower.events.event.EventTarget;
import com.send.xpower.modules.*;
import com.send.xpower.utils.MinecraftInstance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModuleManager extends MinecraftInstance implements EventInterface {
    private final Map<String, Module> modules = new HashMap<>();

    public void registerModules() {
        Chat.LOGGER.info("[ModuleManager] Loading Modules...");
        this.registerModule(
                Killaura.class,
                HUD.class,
                Eagle.class,
                FastPlace.class,
                EntitySpeed.class,
                Stuck.class,
                AutoTool.class,
                ChestStealer.class,
                ClickGui.class,
                Velocity.class,
                Fly.class,
                Cape.class,
                Teams.class,
                AntiBot.class,
                FullBright.class,
                Animations.class,
                NoJumpDelay.class,
                KillChat.class,
                Timer.class,
                Blink.class,
                SuperKB.class,
                Disabler.class,
                Target.class,
                AntiKick.class,
                NoSlow.class,
                Rotations.class,
                GuiMove.class,
                FakeLag.class,
                Sneak.class,
                FreeCam.class,
                AutoClip.class,
                BedBreaker.class,
                AutoPlay.class,
                ForceUnicodeChat.class,
                ClientSpoof.class,
                HackerDetector.class,
                AutoSoup.class,
                LagChecker.class,
                Ambience.class,
                AntiBlind.class,
                AttackEffects.class,
                InvManager.class,
                CustomRGB.class,
                KeepSprint.class,
                NoFall.class,
                AntiExploit.class,
                PacketDisabler.class,
                FastBreak.class,
                ESP.class,
                Projectiles.class,
                Gapple.class,
                Scaffold.class,
                Sprint.class,
                ClientSetting.class
        );
        XPowerClient.eventManager.register(this);
    }

    @SafeVarargs
    private void registerModule(Class<? extends Module>... moduleClasses) {
        for (Class<? extends Module> oclass : moduleClasses) {
            try {
                Module module = oclass.getDeclaredConstructor().newInstance();
                this.modules.put(module.getName().toLowerCase(), module);
            } catch (Exception exception) {
                Chat.LOGGER.error("[ModuleManager] Failed to load module: {}", oclass.getName(), exception);
            }
        }
    }

    public Module getModuleByName(String name) {
        return this.modules.get(name.toLowerCase());
    }

    public <T extends Module> T getModule(Class<T> moduleClass) {
        return this.modules.values().stream().filter(moduleClass::isInstance).map(moduleClass::cast).findFirst().orElse(null);
    }

    public List<Module> moduleList() {
        return new ArrayList<>(this.modules.values());
    }

    @EventTarget
    private void onKey(KeyEvent event) {
        if (mc.screen == null) {
            this.modules.values().stream().filter(module -> module.getKey() != 0 && event.getKey() == module.getKey()).forEach(Module::toggle);
        }
    }

    @Override
    public boolean handleEvents() {
        return true;
    }

    public List<Module> getModulesByCategory(Category category) {
        List<Module> list = new ArrayList<>();

        for (Module module : this.modules.values()) {
            if (module.category == category) {
                list.add(module);
            }
        }

        return list;
    }
}
