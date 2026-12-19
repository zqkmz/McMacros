package com.mcmacros.macro.client.api.event.impl;

import com.mcmacros.doclet.DocletCategory;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.core.event.BaseEvent;
import com.mcmacros.macro.core.event.Event;

/**
 * Fires during JVM shutdown from a shutdown hook registered by McMacros. It has no payload.
 * Listener work may not finish before the process exits. This event does not fire when leaving a
 * world while the game continues running; use
 * {@link com.mcmacros.macro.client.api.event.impl.world.EventDisconnect} for that transition.
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("System/Lifecycle")
@Event(value = "QuitGame")
public class EventQuitGame extends BaseEvent {

    /** Initializes the event with the McMacros client core as its runner; construction does not dispatch it. */
    public EventQuitGame() {
        super(McMacrosClient.clientCore);
    }

    /** Returns a diagnostic string containing the event name and an empty-brace payload marker, not JSON.
     * @return the event name followed by {@code :{}}
     */
    @Override
    public String toString() {
        return String.format("%s:{}", this.getEventName());
    }

}
