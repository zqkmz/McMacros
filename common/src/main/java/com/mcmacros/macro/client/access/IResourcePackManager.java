package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
@DocletIgnore
public interface IResourcePackManager {
    void mcmacros_disableServerPacks(boolean disable);

    boolean mcmacros_isServerPacksDisabled();

}
