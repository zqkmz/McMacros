package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IAbstractMountInventoryScreen;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.AbstractMountInventoryScreen")
@DocletIgnore
public class MixinAbstractMountInventoryScreen implements IAbstractMountInventoryScreen {
    @Shadow
    protected LivingEntity mount;

    @Override
    public LivingEntity mcmacros_getEntity() {
        return mount;
    }

}
