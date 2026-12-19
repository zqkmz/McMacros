package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.util.SimpleBitStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IPackedIntegerArray;

@Mixin(SimpleBitStorage.class)
@DocletIgnore
public class MixinPackedIntegerArray implements IPackedIntegerArray {
    @Shadow
    @Final
    private long mask;

    @Shadow
    @Final
    private int valuesPerLong;

    @Shadow
    @Final
    private int divideMul;

    @Shadow
    @Final
    private int divideAdd;

    @Shadow
    @Final
    private int divideShift;

    @Override
    public long mcmacros_getMaxValue() {
        return mask;
    }

    @Override
    public int mcmacros_getElementsPerLong() {
        return valuesPerLong;
    }

    @Override
    public int mcmacros_getIndexScale() {
        return divideMul;
    }

    @Override
    public int mcmacros_getIndexOffset() {
        return divideAdd;
    }

    @Override
    public int mcmacros_getIndexShift() {
        return divideShift;
    }

}
