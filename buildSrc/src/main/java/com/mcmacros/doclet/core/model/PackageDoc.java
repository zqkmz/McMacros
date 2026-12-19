package com.mcmacros.doclet.core.model;

import com.mcmacros.doclet.DocletIgnore;

import java.util.List;

@DocletIgnore
public record PackageDoc(String name, List<ClassDoc> classes) {
}
