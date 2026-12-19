package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;

import java.util.List;

@DocletIgnore
public interface IRecipeBookResults {

    List<RecipeCollection> mcmacros_getResultCollections();

}
