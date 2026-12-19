package com.mcmacros.macro.fabric.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.gui.screens.KeyMacrosScreen;
import com.mcmacros.ui.BaseScreen;

public class ModMenuEntry implements ModMenuApi {
    private final JsMacroScreen mcmacrosscreenfactory = new JsMacroScreen();

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return mcmacrosscreenfactory;
    }

    public static class JsMacroScreen implements ConfigScreenFactory<BaseScreen> {
        @Override
        public BaseScreen create(Screen parent) {
            if (McMacrosClient.prevScreen == null) {
                McMacrosClient.prevScreen = new com.mcmacros.macro.client.gui.screens.McMacrosScreen(null);
            }

            return McMacrosClient.prevScreen;
        }

    }

}
