package com.mcmacros.macro.client.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.gui.screens.McMacrosScreen;
import com.mcmacros.macro.client.gui.screens.NewMacroScreen;
import com.mcmacros.macro.client.util.GuiCompat;
import com.mcmacros.macro.core.config.ScriptTrigger;
import com.mcmacros.macro.core.service.ServiceTrigger;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * For developing McMacros only: with {@code -Dmcmacros.dev.preview=list} (or {@code new}) the game opens the
 * McMacros screen on the title screen, filled with a few example macros, so the screens can be checked
 * without playing. Does nothing in normal play, where the property is not set.
 */
public final class DevPreview {
    private DevPreview() {
    }

    private static final String MODE = System.getProperty("mcmacros.dev.preview");
    private static boolean done;
    private static int ticks;

    public static void tick(Minecraft mc) {
        if (MODE == null || done || !(GuiCompat.screen(mc) instanceof TitleScreen)) return;
        if (++ticks < 40) return;
        done = true;
        seed();
        Screen screen = new McMacrosScreen(null);
        if (MODE.equals("new")) screen = new NewMacroScreen(screen);
        GuiCompat.setScreen(mc, screen);
    }

    private static void seed() {
        String loop = "while (true) {\n    Client.waitTick(20);\n}\n";
        service("エンド遠征", "end_flight.js", "key.keyboard.r", loop, true);
        service("骨ショップ", "bone_buyer.js", "key.keyboard.b", loop, true);
        service("苔ブレイカー", "moss_breaker.js", "key.keyboard.g", loop, false);
        service("自動攻撃", "auto_attack.js", "key.keyboard.v", loop, false);
        File join = file("on_join.js", "Chat.log(\"joined\");\n");
        boolean has = false;
        for (ScriptTrigger t : McMacrosClient.clientCore.eventRegistry.getScriptTriggers()) {
            if (t.scriptFile != null && t.scriptFile.toString().equals(join.getName())) has = true;
        }
        if (!has) {
            McMacrosClient.clientCore.eventRegistry.addScriptTrigger(new ScriptTrigger(ScriptTrigger.TriggerType.EVENT, "JoinServer", Path.of(join.getName()), true, false));
            McMacrosClient.clientCore.profile.saveProfile();
        }
    }

    private static void service(String name, String fileName, String key, String code, boolean start) {
        file(fileName, code);
        if (!McMacrosClient.clientCore.services.getServices().contains(name)) {
            ServiceTrigger t = new ServiceTrigger(Path.of(fileName), false);
            t.toggleKey = key;
            McMacrosClient.clientCore.services.registerService(name, t);
        }
        if (start && !McMacrosClient.clientCore.services.isRunning(name)) {
            McMacrosClient.clientCore.services.startService(name);
        }
        McMacrosClient.clientCore.services.save();
    }

    private static File file(String name, String code) {
        File f = new File(McMacrosClient.clientCore.config.macroFolder, name);
        if (!f.exists()) {
            try {
                Files.createDirectories(f.getParentFile().toPath());
                Files.writeString(f.toPath(), code, StandardCharsets.UTF_8);
            } catch (IOException ignored) {
            }
        }
        return f;
    }
}
