package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >=1.21.10 <26.1 {
/*import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.item.ItemStackRenderState;
//? if >=1.21.11 {
/^import net.minecraft.client.renderer.rendertype.RenderType;
^///?} else {
import net.minecraft.client.renderer.RenderType;
//?}

import java.util.List;

@DocletIgnore
@Mixin(ItemStackRenderState.LayerRenderState.class)
public interface MixinItemStackRenderStateLayer {

    @Accessor("quads")
    List<BakedQuad> mcmacros$getQuads();

    @Accessor("tintLayers")
    int[] mcmacros$getTintLayers();

    @Accessor("renderType")
    RenderType mcmacros$getRenderType();

    @Accessor("foilType")
    ItemStackRenderState.FoilType mcmacros$getFoilType();

    @Accessor("transform")
    ItemTransform mcmacros$getTransform();

}
*///?} else {

@DocletIgnore
public interface MixinItemStackRenderStateLayer {
}
//?}
