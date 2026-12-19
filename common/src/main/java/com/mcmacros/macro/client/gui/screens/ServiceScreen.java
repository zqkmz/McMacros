package com.mcmacros.macro.client.gui.screens;

import com.mcmacros.doclet.DocletIgnore;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.config.ClientConfigV2;
import com.mcmacros.macro.client.gui.containers.ServiceContainer;
import com.mcmacros.macro.client.gui.containers.ServiceListTopbar;
import com.mcmacros.macro.client.gui.overlays.FileChooser;
import com.mcmacros.macro.core.service.ServiceTrigger;
import com.mcmacros.ui.containers.MultiElementContainer;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

//? if >1.21.8 {
/*import net.minecraft.client.input.KeyEvent;
*///?}

@DocletIgnore
public class ServiceScreen extends MacroScreen {

    public ServiceScreen(Screen parent) {
        super(parent);
    }

    @Override
    protected void init() {
        super.init();
        serviceScreen.setColor(0x4FFFFFFF);
        List<String> services = new ArrayList<>(McMacrosClient.clientCore.services.getServices());

        services.sort(McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).getServiceSortComparator());

        for (String service : services) {
            addService(service);
        }
    }

    /** The row waiting for its new toggle key, or null. */
    private ServiceContainer capturing;

    @Override
    protected boolean servicesOnly() {
        return true;
    }

    /** Starts waiting for a key for the given row's toggle key. Delete or Backspace removes the key. */
    public void startCapture(ServiceContainer row) {
        if (capturing != null) capturing.setCapturing(false);
        capturing = row;
        row.setCapturing(true);
    }

    @Override
    //? if >1.21.8 {
    /*public boolean keyReleased(KeyEvent keyEvent) {
        int keyCode = keyEvent.key();
        String keyName = InputConstants.getKey(keyEvent).getName();
    *///?} else {
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        String keyName = InputConstants.getKey(keyCode, scanCode).getName();
    //?}
        if (capturing != null) {
            ServiceContainer row = capturing;
            capturing = null;
            boolean clear = keyCode == InputConstants.KEY_DELETE || keyCode == InputConstants.KEY_BACKSPACE;
            row.setToggleKey(clear ? "" : keyName);
            McMacrosClient.clientCore.services.save();
            return true;
        }
        //? if >1.21.8 {
        /*return super.keyReleased(keyEvent);
        *///?} else {
        return super.keyReleased(keyCode, scanCode, modifiers);
        //?}
    }

    public void addService(String service) {
        macros.add(new ServiceContainer(this.width / 12, topScroll + macros.size() * 16, this.width * 5 / 6, 14, this.font, this, service));
        macroScroll.setScrollPages(((macros.size() + 1) * 16) / (double) Math.max(1, this.height - 40));
    }

    @Override
    public void removeMacro(MultiElementContainer<MacroScreen> macro) {
        for (AbstractWidget b : macro.getButtons()) {
            removeWidget(b);
        }
        McMacrosClient.clientCore.services.unregisterService(((ServiceContainer) macro).service);
        macros.remove(macro);
        setMacroPos();
    }

    @Override
    public void setFile(MultiElementContainer<MacroScreen> macro) {
        ServiceTrigger m = ((ServiceContainer) macro).getTrigger();
        final File file;
        if (m.file.isAbsolute()) {
            file = m.file.toFile();
        } else {
            file = McMacrosClient.clientCore.config.macroFolder.toPath().resolve(m.file).toFile();
        }
        File dir = McMacrosClient.clientCore.config.macroFolder;
        if (!file.equals(McMacrosClient.clientCore.config.macroFolder)) {
            dir = file.getParentFile();
        }
        openOverlay(new FileChooser(width / 4, height / 4, width / 2, height / 2, this.font, dir, file, this, ((ServiceContainer) macro)::setFile, this::editFile));
    }

    @Override
    protected MultiElementContainer<MacroScreen> createTopbar() {
        return (MultiElementContainer) new ServiceListTopbar(this, this.width / 12, 25, this.width * 5 / 6, 14, this.font);
    }

    @Override
    public void onClose() {
        McMacrosClient.clientCore.services.save();
        super.onClose();
    }

}
