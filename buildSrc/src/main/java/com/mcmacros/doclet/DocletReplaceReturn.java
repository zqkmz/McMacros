package com.mcmacros.doclet;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@DocletIgnore
@Documented
@Retention(RetentionPolicy.SOURCE)
public @interface DocletReplaceReturn {
    String value();

}
