package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * @author Etheradon
 * @since 1.8.4
 */
@Mixin(AnvilScreen.class)
@DocletIgnore
public interface MixinAnvilScreen {

    @Accessor("name")
    EditBox getNameField();

}
