package com.mcmacros.macro.client.mixin.events;

import com.mcmacros.doclet.DocletIgnore;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mcmacros.macro.client.util.ContainerInputCompat;
import com.mcmacros.macro.client.util.SlotClickEvents;

import java.lang.reflect.Field;
import java.util.Arrays;

//? if >=26.1 {
/*import net.minecraft.world.inventory.ContainerInput;
*///? } else {
import net.minecraft.world.inventory.ClickType;
//? }

@Mixin(CreativeModeInventoryScreen.class)
@DocletIgnore
public abstract class MixinCreativeInventoryScreen {

    @Unique
    private static Class<? extends Slot> mcmacros$lockableSlot;

    @Unique
    private static Class<? extends Slot> mcmacros$creativeSlot;

    @Unique
    private static Field mcmacros$slotInCreativeSlot;

    @Unique
    private synchronized Slot mcmacros$getSlotFromCreativeSlot(Slot in) {
        if (in.getClass().equals(Slot.class)) {
            return in;
        }
        boolean lockable = in.getClass().equals(mcmacros$lockableSlot);
        boolean creative = in.getClass().equals(mcmacros$creativeSlot);
        if (lockable) {
            return in;
        }
        if (creative) {
            try {
                return (Slot) mcmacros$slotInCreativeSlot.get(in);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        if (mcmacros$lockableSlot == null || mcmacros$creativeSlot == null) {
            // define creative/lockable slot classes
            try {
                Class<? extends Slot> unknown = in.getClass();
                Field slotField = Arrays.stream(unknown.getDeclaredFields())
                        .filter(e -> e.getType().equals(Slot.class))
                        .findFirst()
                        .orElse(null);
                if (slotField == null) {
                    mcmacros$lockableSlot = unknown;
                } else {
                    mcmacros$slotInCreativeSlot = slotField;
                    mcmacros$slotInCreativeSlot.setAccessible(true);
                    mcmacros$creativeSlot = unknown;
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return mcmacros$getSlotFromCreativeSlot(in);
        }
        throw new NullPointerException("Unknown slot class");
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    //? if >=26.1 {
    /*public void beforeMouseClick(Slot slot, int slotId, int buttonNum, ContainerInput actionType, CallbackInfo ci) {
    *///? } else {
    public void beforeMouseClick(Slot slot, int slotId, int buttonNum, ClickType actionType, CallbackInfo ci) {
    //? }
        if (slot != null) {
            slotId = mcmacros$getSlotFromCreativeSlot(slot).index;
        }

        if (SlotClickEvents.fire((AbstractContainerScreen<?>) (Object) this,
                ContainerInputCompat.actionId(actionType),
                ContainerInputCompat.isThrow(actionType),
                buttonNum, slotId)) {
            ci.cancel();
        }
    }

}
