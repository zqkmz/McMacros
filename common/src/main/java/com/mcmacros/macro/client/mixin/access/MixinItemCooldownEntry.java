package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IItemCooldownEntry;

@Mixin(targets = "net.minecraft.world.item.ItemCooldowns$CooldownInstance")
@DocletIgnore
public class MixinItemCooldownEntry implements IItemCooldownEntry {

    @Shadow
    @Final
    int startTime;

    @Shadow
    @Final
    int endTime;

    @Override
    public int mcmacros_getStartTick() {
        return startTime;
    }

    @Override
    public int mcmacros_getEndTick() {
        return endTime;
    }

}
