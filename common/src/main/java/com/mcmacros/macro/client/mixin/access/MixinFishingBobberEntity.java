package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * @author Etheradon
 * @since 1.8.4
 */
@Mixin(FishingHook.class)
@DocletIgnore
public interface MixinFishingBobberEntity {

    @Accessor("biting")
    boolean getCaughtFish();

}
