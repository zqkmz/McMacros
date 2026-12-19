package com.mcmacros.macro.client.mixin.access;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.access.IInventory;
import com.mcmacros.macro.client.config.ClientConfigV2;

@DocletIgnore
@Mixin(AbstractContainerScreen.class)
public class MixinHandledScreen<T extends AbstractContainerMenu> extends Screen implements IInventory {

    protected MixinHandledScreen(Component title) {
        super(title);
    }

    @Shadow
    private Slot getHoveredSlot(double x, double y) {
        return null;
    }

    @Shadow
    @Final
    protected T menu;

    @Shadow
    protected int leftPos;

    @Shadow
    protected int topPos;

    @Override
    public int mcmacros$getX() {
        return leftPos;
    }

    @Override
    public int mcmacros$getY() {
        return topPos;
    }

    @Override
    public Slot mcmacros_getSlotUnder(double x, double y) {
        return getHoveredSlot(x, y);
    }

    //? if >=26.1 {
    /*@Inject(method = "extractSlot", at = @At("TAIL"))
    private void onDrawSlot(GuiGraphicsExtractor guiGraphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
    *///? } else if >=1.21.11 {
    /*@Inject(method = "renderSlot", at = @At("TAIL"))
    private void onDrawSlot(GuiGraphics guiGraphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
    *///? } else {
    @Inject(method = "renderSlot", at = @At("TAIL"))
    private void onDrawSlot(GuiGraphics guiGraphics, Slot slot, CallbackInfo ci) {
    //? }
        if (!McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).showSlotIndexes) return;

        if (!slot.isActive()) return;

        int index = menu.slots.indexOf(slot);
        //? if >=26.1 {
        /*guiGraphics.text(Minecraft.getInstance().font, String.valueOf(index), slot.x, slot.y, 0xCCFFFFFF, false);
        *///? } else {
        guiGraphics.drawString(Minecraft.getInstance().font, String.valueOf(index), slot.x, slot.y, 0xCCFFFFFF, false);
        //? }
    }

}
