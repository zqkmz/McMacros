package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.world.inventory.Slot;

@DocletIgnore
public interface IInventory {
    int mcmacros$getX();

    int mcmacros$getY();

    Slot mcmacros_getSlotUnder(double x, double y);

}
