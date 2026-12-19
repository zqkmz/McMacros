package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.network.chat.Component;

@DocletIgnore
public interface IPlayerListHud {
    Component mcmacros_getHeader();

    Component mcmacros_getFooter();

}
