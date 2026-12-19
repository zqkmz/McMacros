package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
@DocletIgnore
public interface IMixinEntity {

    void mcmacros_setGlowingColor(int glowingColor);

    void mcmacros_resetColor();

    /**
     * @param glowing {@code 0} forces glowing off, {@code 2} forces it on, and any other value leaves the entity's normal glowing result unchanged
     */
    void mcmacros_setForceGlowing(int glowing);

}
