package com.mcmacros.doclet;

import java.lang.annotation.*;

@DocletIgnore
@Documented
@Retention(RetentionPolicy.SOURCE)
@Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.CONSTRUCTOR})
public @interface DocletReplaceTypeParams {
    String value();
}
