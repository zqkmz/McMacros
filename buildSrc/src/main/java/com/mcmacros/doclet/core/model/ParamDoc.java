package com.mcmacros.doclet.core.model;

import com.mcmacros.doclet.DocletIgnore;

@DocletIgnore
public record ParamDoc(String name, TypeRef type, boolean varArgs, String description) {
}
