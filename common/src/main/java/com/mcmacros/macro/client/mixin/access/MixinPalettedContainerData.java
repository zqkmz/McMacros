package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IPalettedContainerData;

@Mixin(targets = "net.minecraft.world.level.chunk.PalettedContainer$Data")
@DocletIgnore
public class MixinPalettedContainerData<T> implements IPalettedContainerData<T> {

    @Shadow
    @Final
    private BitStorage storage;

    @Shadow
    @Final
    private Palette<T> palette;

    @Override
    public BitStorage mcmacros_getStorage() {
        return storage;
    }

    @Override
    public Palette<T> mcmacros_getPalette() {
        return palette;
    }

}
