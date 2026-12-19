package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * @author Etheradon
 * @since 1.8.4
 */
@Mixin(Creeper.class)
@DocletIgnore
public interface MixinCreeperEntity {

    @Accessor("swell")
    int getFuseTime();

    @Accessor("maxSwell")
    int getMaxFuseTime();

}
