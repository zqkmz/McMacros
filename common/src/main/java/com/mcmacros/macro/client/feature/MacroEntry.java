package com.mcmacros.macro.client.feature;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.core.config.ScriptTrigger;
import com.mcmacros.macro.core.service.ServiceManager;
import com.mcmacros.macro.core.service.ServiceTrigger;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * One row of the McMacros list. A macro is either a service (runs until stopped, started and stopped with a
 * key or the switch) or an event macro (runs each time an event such as joining a server happens).
 */
public final class MacroEntry {
    public enum Kind { SERVICE, EVENT }

    public final Kind kind;
    /** Service name, for services. */
    public final String service;
    /** The event trigger, for event macros. */
    public final ScriptTrigger trigger;

    private MacroEntry(Kind kind, String service, ScriptTrigger trigger) {
        this.kind = kind;
        this.service = service;
        this.trigger = trigger;
    }

    /** All services, then all event macros, in a stable order. */
    public static List<MacroEntry> all() {
        List<MacroEntry> list = new ArrayList<>();
        ServiceManager services = services();
        List<String> names = new ArrayList<>(services.getServices());
        names.sort(String.CASE_INSENSITIVE_ORDER);
        for (String name : names) list.add(new MacroEntry(Kind.SERVICE, name, null));
        List<ScriptTrigger> events = new ArrayList<>();
        for (ScriptTrigger t : McMacrosClient.clientCore.eventRegistry.getScriptTriggers()) {
            if (t.triggerType == ScriptTrigger.TriggerType.EVENT) events.add(t);
        }
        // the registry has no fixed order, so sort to keep the list from jumping around
        events.sort((x, y) -> String.valueOf(x.scriptFile).compareToIgnoreCase(String.valueOf(y.scriptFile)));
        for (ScriptTrigger t : events) list.add(new MacroEntry(Kind.EVENT, null, t));
        return list;
    }

    private static ServiceManager services() {
        return McMacrosClient.clientCore.services;
    }

    /** Identifies the same macro across list refreshes. */
    public boolean sameAs(MacroEntry other) {
        if (other == null || other.kind != kind) return false;
        return kind == Kind.SERVICE ? service.equals(other.service) : trigger == other.trigger;
    }

    public ServiceTrigger serviceTrigger() {
        return kind == Kind.SERVICE ? services().getTrigger(service) : null;
    }

    public String name() {
        if (kind == Kind.SERVICE) return service;
        String f = fileName();
        int slash = Math.max(f.lastIndexOf('/'), f.lastIndexOf('\\'));
        String base = f.substring(slash + 1);
        int dot = base.lastIndexOf('.');
        return dot > 0 ? base.substring(0, dot) : base;
    }

    /** Script path relative to the macro folder, with forward slashes. */
    public String fileName() {
        Path p = kind == Kind.SERVICE ? (serviceTrigger() == null ? null : serviceTrigger().file) : trigger.scriptFile;
        return p == null ? "" : p.toString().replace('\\', '/');
    }

    public File file() {
        return new File(McMacrosClient.clientCore.config.macroFolder, fileName());
    }

    /** Running (services) or switched on (event macros). */
    public boolean isOn() {
        return kind == Kind.SERVICE ? services().isRunning(service) : trigger.enabled;
    }

    public String toggleKey() {
        ServiceTrigger t = serviceTrigger();
        return t == null ? "" : t.getToggleKey();
    }

    /** How the macro is started, e.g. "キーでオン・オフ" or the event in words. */
    public Component howItStarts() {
        if (kind == Kind.SERVICE) {
            return Component.translatable(toggleKey().isEmpty() ? "mcmacros.how.manual" : "mcmacros.how.toggle");
        }
        return eventName(trigger.event);
    }

    /** An event name in words, e.g. "サーバーに入った時" for JoinServer. */
    public static Component eventName(String event) {
        String key = "mcmacros.event." + event;
        return I18n.exists(key) ? Component.translatable(key) : Component.literal(event);
    }

    /** Key name for the badge, or a dash when there is none. */
    public String keyLabel() {
        String key = toggleKey();
        if (key.isEmpty()) return "—";
        return McMacrosClient.getKeyText(key).getString();
    }

    /** "動作中 1:23:45", "停止中", "待機中" or "オフ". */
    public Component status() {
        if (kind == Kind.SERVICE) {
            if (!isOn()) return Component.translatable("mcmacros.status.stopped");
            long ms = McServices.runningMillis(service);
            return Component.translatable("mcmacros.status.running", McServices.formatDuration(Math.max(ms, 0)));
        }
        return Component.translatable(trigger.enabled ? "mcmacros.status.waiting" : "mcmacros.status.off");
    }

    /** Running time for services, or an empty string. */
    public String runningTime() {
        if (kind != Kind.SERVICE || !isOn()) return "";
        return McServices.formatDuration(Math.max(McServices.runningMillis(service), 0));
    }

    /** The switch: starts or stops a service, or turns an event macro on or off. */
    public void toggle() {
        if (kind == Kind.SERVICE) {
            McServices.toggle(service);
        } else {
            trigger.enabled = !trigger.enabled;
            McMacrosClient.clientCore.profile.saveProfile();
        }
    }

    /** Removes the macro from the list. The script file itself is kept. */
    public void delete() {
        if (kind == Kind.SERVICE) {
            if (services().isRunning(service)) services().stopService(service);
            services().unregisterService(service);
            services().save();
        } else {
            McMacrosClient.clientCore.eventRegistry.removeScriptTrigger(trigger);
            McMacrosClient.clientCore.profile.saveProfile();
        }
    }

    public boolean matches(String query) {
        if (query == null || query.isBlank()) return true;
        String q = query.toLowerCase();
        return name().toLowerCase().contains(q) || fileName().toLowerCase().contains(q) || keyLabel().toLowerCase().contains(q);
    }
}
