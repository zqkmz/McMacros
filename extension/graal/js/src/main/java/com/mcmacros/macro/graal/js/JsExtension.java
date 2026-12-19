package com.mcmacros.macro.graal.js;

import com.mcmacros.doclet.DocletIgnore;
import org.graalvm.polyglot.Context;
import com.mcmacros.macro.core.Core;
import com.mcmacros.macro.core.extensions.Extension;

@DocletIgnore
public class JsExtension implements Extension {

    @Override
    public String getExtensionName() {
        return "graaljs";
    }

    @Override
    public void init(Core<?, ?> runner) {
        Thread t = new Thread(() -> {
            Context.Builder build = Context.newBuilder("js");
            Context con = build.build();
            con.eval("js", "console.log('js pre-loaded.')");
            con.close();
        });
        t.start();
    }

}
