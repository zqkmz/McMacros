package com.mcmacros.macro.client.api.event.impl.player;

import com.mcmacros.doclet.DocletCategory;

import net.minecraft.world.entity.Entity;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.api.helper.world.entity.EntityHelper;
import com.mcmacros.macro.core.event.BaseEvent;
import com.mcmacros.macro.core.event.Event;

/**
 * Fires after the local player's entity-attack action.
 * <pre>
 * McMacros.on("AttackEntity", JavaWrapper.methodToJava(function (event) {
 *   if (event.entity instanceof EntityHelpers.Player) {
 *     Chat.log(`Attacked player ${event.entity.getName().getString()}`);
 *   }
 * }))
 * </pre>
 */
@DocletCategory("Inputs/Interactions")
@Event("AttackEntity")
public class EventAttackEntity extends BaseEvent {
    /**
     * The attacked entity, wrapped in the most specific
     * {@link com.mcmacros.macro.client.api.helper.world.entity.EntityHelper} subclass for its
     * type. Use {@code instanceof EntityHelpers.Player} and the other namespace types to narrow
     * the wrapper; the {@code as...()} helpers are casts. Its type and name are available from
     * {@link com.mcmacros.macro.client.api.helper.world.entity.EntityHelper#getType() getType()}
     * and {@link com.mcmacros.macro.client.api.helper.world.entity.EntityHelper#getName() getName()}.
     */
    public final EntityHelper<?> entity;

    /**
     * Initializes the event with the client core and wraps the supplied entity.
     * The helper refers to the supplied entity; it is not a copy or snapshot.
     * A {@code null} entity causes {@link NullPointerException} during wrapping.
     *
     * @param entity the Minecraft entity to wrap
     */
    public EventAttackEntity(Entity entity) {
        super(McMacrosClient.clientCore);
        this.entity = EntityHelper.create(entity);
    }

    /**
     * Returns a diagnostic string containing the event name and stored entity helper.
     * The helper's representation is determined by its runtime implementation; the
     * result uses the literal format {@code %s:{"entity": %s}} and is not JSON as a whole.
     *
     * @return the formatted event name and entity-helper representation
     */
    @Override
    public String toString() {
        return String.format("%s:{\"entity\": %s}", this.getEventName(), entity);
    }

}
