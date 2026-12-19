package com.mcmacros.doclet.core;

import com.mcmacros.doclet.DocletIgnore;
import com.mcmacros.doclet.core.model.DocletModel;

@DocletIgnore
public interface Renderer {
    String render(DocletModel model);
}
