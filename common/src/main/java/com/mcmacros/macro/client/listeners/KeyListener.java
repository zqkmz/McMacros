package com.mcmacros.macro.client.listeners;

import com.mcmacros.doclet.DocletIgnore;
import com.mojang.blaze3d.platform.InputConstants;
import com.mcmacros.macro.client.api.event.impl.EventKey;
import com.mcmacros.macro.core.Core;
import com.mcmacros.macro.core.config.ScriptTrigger;
import com.mcmacros.macro.core.event.BaseEvent;
import com.mcmacros.macro.core.event.BaseListener;
import com.mcmacros.macro.core.language.EventContainer;

@DocletIgnore
public class KeyListener extends BaseListener {
    private int mods;
    private String key;

    public KeyListener(ScriptTrigger macro, Core runner) {
        super(macro, runner);
        StringBuilder mods = new StringBuilder();
        this.mods = 0;
        try {
            String[] comb = macro.event.split("\\+");
            int i = 0;
            for (String key : comb) {
                if (++i == comb.length) {
                    this.key = key;
                } else {
                    if (i > 1) {
                        mods.append("+");
                    }
                    mods.append(key);
                }
            }
            this.mods = EventKey.getModInt(mods.toString());
        } catch (Throwable e) {
            key = InputConstants.UNKNOWN.getName();
        }
    }

    @Override
    public EventContainer<?> trigger(BaseEvent event) {
        if (check((EventKey) event)) {
            return runScript(event);
        }
        return null;
    }

    private boolean check(EventKey event) {
        boolean keyState = event.action == 1;
        if (event.key.equals(key) && (EventKey.getModInt(event.mods) & mods) == mods) {
            return switch (getRawTrigger().triggerType) {
                case KEY_FALLING -> !keyState;
                case KEY_RISING -> keyState;
                default -> true;
            };
        }
        return false;
    }

}
