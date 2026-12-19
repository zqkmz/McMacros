package com.mcmacros.macro.client.gui.screens;

import com.google.common.collect.ImmutableList;
import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.client.gui.screens.Screen;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.config.ClientConfigV2;
import com.mcmacros.macro.client.gui.containers.MacroListTopbar;
import com.mcmacros.macro.core.config.ScriptTrigger;
import com.mcmacros.macro.core.event.BaseListener;
import com.mcmacros.macro.core.event.IEventListener;

import java.util.ArrayList;
import java.util.List;

@DocletIgnore
public class EventMacrosScreen extends MacroScreen {

    public EventMacrosScreen(Screen parent) {
        super(parent);
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        eventScreen.setColor(0x4FFFFFFF);

        ((MacroListTopbar) topbar).updateType(ScriptTrigger.TriggerType.EVENT);

        List<ScriptTrigger> macros = new ArrayList<>();

        for (String event : ImmutableList.copyOf(McMacrosClient.clientCore.eventRegistry.events)) {
            for (IEventListener macro : McMacrosClient.clientCore.eventRegistry.getListeners(event)) {
                if (macro instanceof BaseListener && ((BaseListener) macro).getRawTrigger().triggerType == ScriptTrigger.TriggerType.EVENT) {
                    macros.add(((BaseListener) macro).getRawTrigger());
                }
            }
        }
        if (McMacrosClient.clientCore.eventRegistry.getListeners().containsKey("")) {
            for (IEventListener macro : McMacrosClient.clientCore.eventRegistry.getListeners().get("")) {
                if (macro instanceof BaseListener) {
                    macros.add(((BaseListener) macro).getRawTrigger());
                }
            }
        }

        macros.sort(McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).getSortComparator());

        for (ScriptTrigger macro : macros) {
            addMacro(macro);
        }
    }

}
