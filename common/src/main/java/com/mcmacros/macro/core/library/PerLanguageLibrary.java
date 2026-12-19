package com.mcmacros.macro.core.library;

import com.mcmacros.doclet.DocletIgnore;
import com.mcmacros.macro.core.Core;
import com.mcmacros.macro.core.language.BaseLanguage;

@DocletIgnore
public abstract class PerLanguageLibrary extends BaseLibrary {
    protected Class<? extends BaseLanguage<?, ?>> language;

    public PerLanguageLibrary(Core<?, ?> runner, Class<? extends BaseLanguage<?, ?>> language) {
        super(runner);
        this.language = language;
    }

}
