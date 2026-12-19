package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.gui.screens.inventory.LoomScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.ILoomScreen;

@Mixin(LoomScreen.class)
@DocletIgnore
public class MixinLoomScreen implements ILoomScreen {

    @Shadow
    private boolean displayPatterns;

    @Override
    public boolean mcmacros_canApplyDyePattern() {
        return displayPatterns;
    }

}
