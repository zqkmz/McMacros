package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IPlayerListHud;

@Mixin(PlayerTabOverlay.class)
@DocletIgnore
public class MixinPlayerListHud implements IPlayerListHud {

    @Shadow
    private Component header;

    @Shadow
    private Component footer;

    @Override
    public Component mcmacros_getHeader() {
        return this.header;
    }

    @Override
    public Component mcmacros_getFooter() {
        return this.footer;
    }

}
