package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IRecipeBookWidget;

@Mixin(RecipeBookComponent.class)
@DocletIgnore
public abstract class MixinRecipeBookWidget implements IRecipeBookWidget {
    @Shadow
    @Final
    private RecipeBookPage recipeBookPage;

    @Shadow
    private boolean ignoreTextInput;

    @Shadow
    private ClientRecipeBook book;

    @Override
    public RecipeBookPage mcmacros_getResults() {
        return recipeBookPage;
    }

    @Override
    public boolean mcmacros_isSearching() {
        return ignoreTextInput;
    }

    @Override
    public ClientRecipeBook mcmacros_getRecipeBook() {
        return book;
    }

}
