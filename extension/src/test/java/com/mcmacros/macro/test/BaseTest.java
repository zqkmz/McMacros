package com.mcmacros.macro.test;

import org.junit.jupiter.api.BeforeAll;
import com.mcmacros.macro.core.Core;
import com.mcmacros.macro.core.EventLockWatchdog;
import com.mcmacros.macro.core.event.impl.EventCustom;
import com.mcmacros.macro.core.language.EventContainer;
import com.mcmacros.macro.test.stubs.CoreInstanceCreator;
import com.mcmacros.macro.test.stubs.EventRegistryStub;
import com.mcmacros.macro.test.stubs.ProfileStub;

public abstract class BaseTest {

    private static final Core<ProfileStub, EventRegistryStub> core = CoreInstanceCreator.createCore();

    public abstract String getLang();

    public EventCustom runTestScript(String script) throws InterruptedException {
        return runTestScript(script, 10000);
    }

    public EventCustom runTestScript(String script, int timeout) throws InterruptedException {
        EventCustom event = new EventCustom(core, "test");
        EventContainer<?> ev = core.exec(getLang(), script, null, event, null, null);
        EventLockWatchdog.startWatchdog(ev, null, timeout);
        ev.awaitLock(() -> {});
        return event;
    }

    @BeforeAll
    public static void init() throws InterruptedException {
        core.extensions.loadExtensions();
        Thread.sleep(5000);
    }

}
