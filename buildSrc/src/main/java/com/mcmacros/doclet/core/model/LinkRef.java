package com.mcmacros.doclet.core.model;

import com.mcmacros.doclet.DocletIgnore;

@DocletIgnore
public record LinkRef(String url, boolean external) {
}
