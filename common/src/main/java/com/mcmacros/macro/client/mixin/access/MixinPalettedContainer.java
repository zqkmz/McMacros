package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import com.mcmacros.macro.client.access.IPalettedContainer;
import com.mcmacros.macro.client.access.IPalettedContainerData;

import java.lang.reflect.Field;
import java.util.Arrays;

@Mixin(PalettedContainer.class)
@DocletIgnore
public class MixinPalettedContainer<T> implements IPalettedContainer<T> {

    @Unique
    private Field dataField;

    @Override
    public IPalettedContainerData<T> mcmacros_getData() {
        if (dataField != null) {
            return (IPalettedContainerData<T>) mcmacros$getField(dataField);
        }

        for (Field f : PalettedContainer.class.getDeclaredFields()) {
            if (IPalettedContainerData.class.isAssignableFrom(f.getType())) {
                dataField = f;
                return (IPalettedContainerData<T>) mcmacros$getField(f);
            }
        }
        throw new RuntimeException(Arrays.toString(PalettedContainer.class.getDeclaredFields()));
    }

    @Unique
    private Object mcmacros$getField(Field f) {
        try {
            return f.get(this);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        throw new RuntimeException(Arrays.toString(PalettedContainer.class.getDeclaredFields()));
    }

}
