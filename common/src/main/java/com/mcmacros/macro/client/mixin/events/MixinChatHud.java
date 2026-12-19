package com.mcmacros.macro.client.mixin.events;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mcmacros.macro.client.api.event.impl.EventRecvMessage;
import com.mcmacros.macro.client.api.helper.TextHelper;

//? if >=26.1 {
/*import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
*///? } else {
import net.minecraft.client.GuiMessageTag;
//? }

@Mixin(ChatComponent.class)
class MixinChatHud {
    @Unique
    private EventRecvMessage mcmacros$eventRecvMessage;
    @Unique
    private Component mcmacros$originalMessage;

    //? if >=26.1 {
    /*@Inject(
            method = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onAddMessage(Component contents, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag, CallbackInfo ci) {
    *///? } else {
    @Inject(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onAddMessage1(Component contents, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
    //? }
        mcmacros$originalMessage = contents;
        mcmacros$eventRecvMessage = new EventRecvMessage(contents, signature, tag);
        mcmacros$eventRecvMessage.trigger();
        if (mcmacros$eventRecvMessage.isCanceled()) {
            ci.cancel();
        }
    }

    @Unique
    private boolean mcmacros$modifiedEventRecieve;

    //? if >=26.1 {
    /*@ModifyVariable(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Component modifyChatMessage(Component text) {
    *///? } else {
    @ModifyVariable(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Component modifyChatMessage(Component text) {
    //? }
        mcmacros$modifiedEventRecieve = false;
        if (text == null || mcmacros$eventRecvMessage == null) {
            return null;
        }
        final TextHelper result = mcmacros$eventRecvMessage.text;
        if (result == null) {
            return null;
        }
        if (!result.getRaw().equals(text)) {
            mcmacros$modifiedEventRecieve = true;
            return result.getRaw();
        } else {
            return text;
        }
    }

    @Unique
    private final Component MODIFIED_TEXT = Component.translatable("mcmacros.chat.tag.modified").withStyle(ChatFormatting.UNDERLINE);

    //? if >=26.1 {
    /*@ModifyVariable(
            method = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private GuiMessageTag modifyChatMessageSignature(GuiMessageTag signature) {
    *///? } else {
    @ModifyVariable(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private GuiMessageTag modifyChatMessageSignature(GuiMessageTag signature) {
    //? }
        if (mcmacros$modifiedEventRecieve) {
            MutableComponent text2 = Component.empty().append(MODIFIED_TEXT).append(CommonComponents.NEW_LINE);
            if (signature != null && signature.text() != null) {
                text2.append(mcmacros$originalMessage).append(CommonComponents.NEW_LINE).append(signature.text());
            } else {
                text2.append(mcmacros$originalMessage);
            }
            return new GuiMessageTag(15386724, GuiMessageTag.Icon.CHAT_MODIFIED, text2, "Modified");
        } else {
            return signature;
        }
    }

    //? if >=26.1 {
    /*@Inject(
            method = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cancelEmptyMessages(Component contents, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag, CallbackInfo ci) {
        *///? } else {
    @Inject(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cancelEmptyMessages(Component contents, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
    //? }
        if (contents == null) {
            ci.cancel();
        }
    }

}
