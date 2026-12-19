package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
@DocletIgnore
public interface IChunkSection {

    short mcmacros_getNonEmptyBlockCount();

    short mcmacros_getRandomTickableBlockCount();

    short mcmacros_getNonEmptyFluidCount();

}
