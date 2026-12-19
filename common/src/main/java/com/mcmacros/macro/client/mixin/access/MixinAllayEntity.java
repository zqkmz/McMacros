package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.entity.animal.allay.Allay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * @author Etheradon
 * @since 1.8.4
 */
@Mixin(Allay.class)
@DocletIgnore
public interface MixinAllayEntity {

    @Invoker
    boolean invokeCanDuplicate();

}
