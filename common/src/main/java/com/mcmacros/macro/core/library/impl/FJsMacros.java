package com.mcmacros.macro.core.library.impl;

import com.mcmacros.doclet.DocletIgnore;
import com.mcmacros.macro.core.library.Library;
import com.mcmacros.macro.core.language.BaseScriptContext;

/**
 * Keeps macros written for JsMacros working: the global {@code JsMacros} is the same library as
 * {@code McMacros}, so {@code JsMacros.on(...)} and {@code McMacros.on(...)} do exactly the same thing.
 */
@DocletIgnore
@Library("JsMacros")
public class FJsMacros extends FMcMacros {
    public FJsMacros(BaseScriptContext<?> context) {
        super(context);
    }
}
