package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IMerchantScreen;

@Mixin(MerchantScreen.class)
@DocletIgnore
public abstract class MixinMerchantScreen implements IMerchantScreen {

    @Shadow
    private int shopItem;

    @Shadow
    protected abstract void postButtonClick();

    @Override
    public void mcmacros_selectIndex(int index) {
        shopItem = index;
        postButtonClick();
    }

}
