package com.mcmacros.macro.core.library;

import com.mcmacros.doclet.DocletIgnore;
import com.mcmacros.macro.core.language.BaseScriptContext;

@DocletIgnore
public abstract class PerExecLibrary extends BaseLibrary {
    protected BaseScriptContext<?> ctx;

    public PerExecLibrary(BaseScriptContext<?> context) {
        super(context.runner);
        this.ctx = context;
    }

}
