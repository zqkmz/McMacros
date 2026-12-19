package com.mcmacros.macro.client.api.event.impl.world;

import com.mcmacros.doclet.DocletCategory;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.core.event.BaseEvent;
import com.mcmacros.macro.core.event.Event;

/**
 * Fires after the key-macro check, tick synchronizer, and server-list pinger on each client tick.
 * It fires without a player or loaded world.
 * <pre>
 * const listener = McMacros.on("Tick", JavaWrapper.methodToJava(function () {
 *   // runs on each client tick
 * }));
 * // later
 * McMacros.off(listener);
 * </pre>
 * @author Wagyourtail
 * @since 1.2.7
 */
@DocletCategory("World")
@Event(value = "Tick", oldName = "TICK")
public class EventTick extends BaseEvent {
    /** Initializes this event with the client core; it does not fire the event. */
    public EventTick() {
        super(McMacrosClient.clientCore);
    }

    /** Returns the event name followed by {@code :{}}.
     * @return the event name followed by {@code :{}}
     */
    @Override
    public String toString() {
        return String.format("%s:{}", this.getEventName());
    }

}
