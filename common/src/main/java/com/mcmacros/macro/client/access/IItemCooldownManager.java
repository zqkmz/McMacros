package com.mcmacros.macro.client.access;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.world.item.Item;

import java.util.Map;

@DocletIgnore
public interface IItemCooldownManager {

    Map<Item, IItemCooldownEntry> mcmacros_getCooldownItems();

    int mcmacros_getManagerTicks();

}
