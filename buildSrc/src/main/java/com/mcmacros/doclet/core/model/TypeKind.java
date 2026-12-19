package com.mcmacros.doclet.core.model;

import com.mcmacros.doclet.DocletIgnore;

@DocletIgnore
public enum TypeKind {
    PRIMITIVE,
    DECLARED,
    ARRAY,
    TYPEVAR,
    WILDCARD,
    INTERSECTION,
    UNION,
    VOID,
    UNKNOWN
}
