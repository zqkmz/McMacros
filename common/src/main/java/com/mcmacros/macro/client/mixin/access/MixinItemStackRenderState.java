package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >=1.21.10 <26.1 {
/*import net.minecraft.client.renderer.item.ItemStackRenderState;

@DocletIgnore
@Mixin(ItemStackRenderState.class)
public interface MixinItemStackRenderState {

    @Accessor("activeLayerCount")
    int mcmacros$getActiveLayerCount();

    @Accessor("layers")
    ItemStackRenderState.LayerRenderState[] mcmacros$getLayers();

}
*///?} else {
@DocletIgnore
public interface MixinItemStackRenderState {
}
//?}
