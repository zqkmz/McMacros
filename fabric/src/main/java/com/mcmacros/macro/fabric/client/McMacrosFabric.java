package com.mcmacros.macro.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if <26.1 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.ResourceLocation;
import com.mcmacros.macro.client.mcmacros.McHud;
//?}
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
*///? } else {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//?}
import com.mcmacros.macro.client.McMacros;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.api.classes.inventory.CommandManager;
import com.mcmacros.macro.client.tick.TickBasedEvents;
import com.mcmacros.macro.fabric.client.api.classes.CommandBuilderFabric;
import com.mcmacros.macro.fabric.client.api.classes.CommandManagerFabric;

public class McMacrosFabric implements ModInitializer, ClientModInitializer {

    @Override
    public void onInitializeClient() {
        McMacrosClient.onInitializeClient();
        ClientTickEvents.END_CLIENT_TICK.register(TickBasedEvents::onTick);
        //? if >=26.1 {
        /*KeyMappingHelper.registerKeyMapping(McMacrosClient.keyBinding);
        *///? } else {
        KeyBindingHelper.registerKeyBinding(McMacrosClient.keyBinding);
        //?}
        CommandBuilderFabric.registerEvent();
        //? if <26.1 {
        HudElementRegistry.addLast(ResourceLocation.fromNamespaceAndPath("mcmacros", "running_services"), (graphics, deltaTracker) -> McHud.render(graphics));
        //?}
    }

    @Override
    public void onInitialize() {
        McMacros.onInitialize();

        // initialize loader-specific stuff
        CommandManager.instance = new CommandManagerFabric();
    }

}
