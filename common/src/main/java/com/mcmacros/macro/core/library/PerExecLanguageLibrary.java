package com.mcmacros.macro.core.library;

import com.mcmacros.doclet.DocletIgnore;
import com.mcmacros.macro.core.language.BaseLanguage;
import com.mcmacros.macro.core.language.BaseScriptContext;

@DocletIgnore
public class PerExecLanguageLibrary<U, T extends BaseScriptContext<U>> extends BaseLibrary {
    protected final T ctx;
    protected final Class<? extends BaseLanguage<U, T>> language;

    public PerExecLanguageLibrary(T context, Class<? extends BaseLanguage<U, T>> language) {
        super(context.runner);
        this.language = language;
        this.ctx = context;
    }

}
