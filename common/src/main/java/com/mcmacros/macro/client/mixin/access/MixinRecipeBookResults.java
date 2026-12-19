package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IRecipeBookResults;

import java.util.List;

@Mixin(RecipeBookPage.class)
@DocletIgnore
public class MixinRecipeBookResults implements IRecipeBookResults {

    @Shadow
    private List<RecipeCollection> recipeCollections;

    @Override
    public List<RecipeCollection> mcmacros_getResultCollections() {
        return recipeCollections;
    }

}
