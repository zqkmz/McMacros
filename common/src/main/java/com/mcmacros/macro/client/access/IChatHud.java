package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.network.chat.Component;

@DocletIgnore
public interface IChatHud {

    void mcmacros_addMessageBypass(Component message);

    void mcmacros_addMessageAtIndexBypass(Component message, int index, int time);

}
