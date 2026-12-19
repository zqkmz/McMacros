package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.mcmacros.macro.client.access.IMixinEntity;

@Mixin(Entity.class)
@DocletIgnore
public abstract class MixinEntity implements IMixinEntity {

    @Unique
    private int mcmacros$glowingColor = -1;

    @Unique
    private int mcmacros$forceGlowing = 1;

    @Override
    public void mcmacros_setGlowingColor(int glowingColor) {
        this.mcmacros$glowingColor = glowingColor;
    }

    @Override
    public void mcmacros_resetColor() {
        mcmacros$glowingColor = -1;
    }

    @Inject(method = "getTeamColor()I", cancellable = true, at = @At("HEAD"))
    public void getTeamColorValue(CallbackInfoReturnable<Integer> ci) {
        if (mcmacros$glowingColor != -1) {
            ci.setReturnValue(mcmacros$glowingColor);
            ci.cancel();
        }
    }

    @Override
    public void mcmacros_setForceGlowing(int glowing) {
        mcmacros$forceGlowing = glowing;
    }

    @Inject(method = "isCurrentlyGlowing", at = @At("RETURN"), cancellable = true)
    public void isGlowing(CallbackInfoReturnable<Boolean> cir) {
        if (mcmacros$forceGlowing == 0) {
            cir.setReturnValue(false);
        } else if (mcmacros$forceGlowing == 2) {
            cir.setReturnValue(true);
        }
    }

}
