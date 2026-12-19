package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IFontManager;

import java.util.Map;
import java.util.Set;

@Mixin(FontManager.class)
@DocletIgnore
public class MixinFontManager implements IFontManager {
    @Shadow
    @Final
    private Map<ResourceLocation, FontSet> fontSets;

    @Override
    public Set<ResourceLocation> mcmacros_getFontList() {
        return fontSets.keySet();
    }

}
