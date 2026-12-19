package com.mcmacros.macro.test.stubs;

import com.google.common.collect.ImmutableList;
import com.mcmacros.macro.core.Core;
import com.mcmacros.macro.core.config.ScriptTrigger;
import com.mcmacros.macro.core.event.BaseEventRegistry;

import java.util.List;

public class EventRegistryStub extends BaseEventRegistry {
    public EventRegistryStub(Core runner) {
        super(runner);
    }

    @Override
    public void addScriptTrigger(ScriptTrigger rawmacro) {
        // no-op
    }

    @Override
    public boolean removeScriptTrigger(ScriptTrigger rawmacro) {
        throw new AssertionError("not implemented");
    }

    @Override
    public List<ScriptTrigger> getScriptTriggers() {
        return ImmutableList.of();
    }

}
