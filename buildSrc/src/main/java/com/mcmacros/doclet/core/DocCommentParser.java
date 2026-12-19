package com.mcmacros.doclet.core;

import com.mcmacros.doclet.DocletIgnore;
import com.mcmacros.doclet.core.model.DocComment;

import javax.lang.model.element.Element;

@DocletIgnore
public interface DocCommentParser {
    DocComment parse(Element element);
}
