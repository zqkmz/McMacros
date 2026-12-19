package com.mcmacros.macro.client.mixin.events;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import com.mcmacros.macro.client.api.event.impl.world.EventEntityLoad;
import com.mcmacros.macro.client.api.event.impl.world.EventEntityUnload;

@Mixin(ClientLevel.class)
@DocletIgnore
public class MixinClientWorld {

    @Inject(at = @At("TAIL"), method = "addEntity")
    public void onAddEntity(Entity entity, CallbackInfo ci) {
        new EventEntityLoad(entity).trigger();
    }

    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;onClientRemoval()V"), method = "removeEntity", locals = LocalCapture.CAPTURE_FAILHARD)
    public void onRemoveEntity(int entityId, Entity.RemovalReason removalReason, CallbackInfo ci, Entity entity) {
        new EventEntityUnload(entity, removalReason).trigger();
    }

}
