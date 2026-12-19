package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;

@DocletIgnore
public interface IFontManager {
    Set<ResourceLocation> mcmacros_getFontList();

}
