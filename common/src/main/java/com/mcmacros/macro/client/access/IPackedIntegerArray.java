package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
@DocletIgnore
public interface IPackedIntegerArray {

    long mcmacros_getMaxValue();

    int mcmacros_getElementsPerLong();

    int mcmacros_getIndexScale();

    int mcmacros_getIndexOffset();

    int mcmacros_getIndexShift();

}
