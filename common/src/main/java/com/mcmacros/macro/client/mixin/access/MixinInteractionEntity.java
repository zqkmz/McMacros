package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.entity.Interaction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.mcmacros.macro.client.access.IMixinInteractionEntity;

@Mixin(Interaction.class)
@DocletIgnore
public abstract class MixinInteractionEntity implements IMixinInteractionEntity {

    @Unique
    private boolean mcmacros$canHitOverride = true;

    @Override
    public void mcmacros_setCanHitOverride(boolean value) {
        mcmacros$canHitOverride = value;
    }

    @Inject(method = "isPickable", at = @At("HEAD"), cancellable = true)
    public void overrideCanHit(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(mcmacros$canHitOverride);
    }

}
