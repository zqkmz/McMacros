package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.world.item.trading.MerchantOffers;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.mcmacros.macro.client.access.IMerchantEntity;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.npc.villager.AbstractVillager;
*///? } else {
import net.minecraft.world.entity.npc.AbstractVillager;
//? }

@Mixin(AbstractVillager.class)
@DocletIgnore
public class MixinMerchantEntity implements IMerchantEntity {
    @Shadow
    @Nullable
    protected MerchantOffers offers;

    @Override
    public void mcmacros_refreshOffers() {
        this.offers = null;
    }

}
