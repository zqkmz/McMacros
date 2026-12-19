package com.mcmacros.macro.client.gui.settings.settingcontainer;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.client.gui.Font;
import com.mcmacros.macro.client.gui.settings.SettingsOverlay;
import com.mcmacros.ui.containers.MultiElementContainer;
import com.mcmacros.ui.elements.Scrollbar;

@DocletIgnore
public abstract class AbstractSettingContainer extends MultiElementContainer<SettingsOverlay> {
    public final String[] group;
    public Scrollbar scroll;

    public AbstractSettingContainer(int x, int y, int width, int height, Font textRenderer, SettingsOverlay parent, String[] group) {
        super(x, y, width, height, textRenderer, parent);
        this.group = group;
        init();
    }

    public abstract void addSetting(SettingsOverlay.SettingField<?> setting);

}
