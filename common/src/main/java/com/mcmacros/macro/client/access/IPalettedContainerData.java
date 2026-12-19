package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;

@DocletIgnore
public interface IPalettedContainerData<T> {

    BitStorage mcmacros_getStorage();

    Palette<T> mcmacros_getPalette();

}
