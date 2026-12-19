package com.mcmacros.macro.client.gui.settings.settingfields;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import com.mcmacros.macro.client.gui.settings.SettingsOverlay;
import com.mcmacros.macro.client.gui.settings.settingcontainer.AbstractSettingContainer;
import com.mcmacros.ui.containers.MultiElementContainer;

@DocletIgnore
public abstract class AbstractSettingField<T> extends MultiElementContainer<AbstractSettingContainer> {
    protected final SettingsOverlay.SettingField<T> setting;
    protected final Component settingName;

    public AbstractSettingField(int x, int y, int width, int height, Font textRenderer, AbstractSettingContainer parent, SettingsOverlay.SettingField<T> field) {
        super(x, y, width, height, textRenderer, parent);
        setting = field;
        settingName = Component.translatable(field.option.translationKey());
        init();
    }

}
