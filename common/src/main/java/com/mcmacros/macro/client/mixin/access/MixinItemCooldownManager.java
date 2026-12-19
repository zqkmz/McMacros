package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IItemCooldownEntry;
import com.mcmacros.macro.client.access.IItemCooldownManager;

import java.util.Map;

@Mixin(ItemCooldowns.class)
@DocletIgnore
public class MixinItemCooldownManager implements IItemCooldownManager {

    @Shadow
    @Final
    private Map<Item, IItemCooldownEntry> cooldowns;

    @Shadow
    private int tickCount;

    @Override
    public Map<Item, IItemCooldownEntry> mcmacros_getCooldownItems() {
        return cooldowns;
    }

    @Override
    public int mcmacros_getManagerTicks() {
        return tickCount;
    }

}
