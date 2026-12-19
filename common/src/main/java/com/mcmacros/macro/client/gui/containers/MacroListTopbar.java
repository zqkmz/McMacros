package com.mcmacros.macro.client.gui.containers;

import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.config.ClientConfigV2;
import com.mcmacros.macro.client.config.Sorting;
import com.mcmacros.macro.client.gui.screens.MacroScreen;
import com.mcmacros.macro.core.config.ScriptTrigger;
import com.mcmacros.ui.containers.MultiElementContainer;
import com.mcmacros.ui.elements.Button;

import java.nio.file.Path;

@DocletIgnore
public class MacroListTopbar extends MultiElementContainer<MacroScreen> {
    public ScriptTrigger.TriggerType deftype;
    private Button type;

    public MacroListTopbar(MacroScreen parent, int x, int y, int width, int height, Font textRenderer, ScriptTrigger.TriggerType deftype) {
        super(x, y, width, height, textRenderer, parent);
        this.deftype = deftype;
        init();
    }

    @Override
    public void init() {
        super.init();

        int w = width - 12;

        addRenderableWidget(new Button(x + 1, y + 1, w / 12 - 1, height - 3, textRenderer, McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).sortMethod == Sorting.MacroSortMethod.Enabled ? 0x3FFFFFFF : 0, 0xFF000000, 0x7F7F7F7F, 0xFFFFFFFF, Component.translatable("mcmacros.enabledstatus"), (btn) -> {
            McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).sortMethod = Sorting.MacroSortMethod.Enabled;
            parent.reload();
        }));

        type = addRenderableWidget(new Button(x + w / 12 + 1, y + 1, (w / 4) - (w / 12) - 1, height - 3, textRenderer, McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).sortMethod == Sorting.MacroSortMethod.TriggerName ? 0x3FFFFFFF : 0, 0xFF000000, 0x7F7F7F7F, 0xFFFFFFFF, Component.translatable(deftype == ScriptTrigger.TriggerType.EVENT ? "mcmacros.events" : "mcmacros.keys"), (btn) -> {
            McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).sortMethod = Sorting.MacroSortMethod.TriggerName;
            parent.reload();
        }));

        addRenderableWidget(new Button(x + (w / 4) + 1, y + 1, w * 3 / 4 - 3 - 30, height - 3, textRenderer, McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).sortMethod == Sorting.MacroSortMethod.FileName ? 0x3FFFFFFF : 0, 0xFF000000, 0x7F7F7F7F, 0xFFFFFFFF, Component.translatable("mcmacros.file"), (btn) -> {
            McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).sortMethod = Sorting.MacroSortMethod.FileName;
            parent.reload();
        }));

        addRenderableWidget(new Button(x + w - 32, y + 1, 30, height - 3, textRenderer, 0, 0xFF000000, 0x7F7F7F7F, 0xFFFFFFFF, Component.translatable("mcmacros.run"), (btn) -> {
            parent.runFile();
        }));

        addRenderableWidget(new Button(x + w - 1, y + 1, 11, height - 3, textRenderer, 0, 0xFF000000, 0x7F7F7F7F, 0xFFFFFFFF, Component.literal("+"), (btn) -> {
            ScriptTrigger macro = new ScriptTrigger(deftype, "", Path.of(".").normalize(), false, false);
            McMacrosClient.clientCore.eventRegistry.addScriptTrigger(macro);
            parent.addMacro(macro);
        }));
    }

    public void updateType(ScriptTrigger.TriggerType type) {
        this.deftype = type;
        this.type.setMessage(Component.translatable(deftype == ScriptTrigger.TriggerType.EVENT ? "mcmacros.events" : "mcmacros.keys"));
    }

    @Override
    //? if >=26.1 {
    /*public void extractRenderState(final GuiGraphicsExtractor drawContext, int mouseX, int mouseY, final float delta) {
    *///? } else {
    public void render(final GuiGraphics drawContext, int mouseX, int mouseY, final float delta) {
    //? }
        drawContext.fill(x, y, x + width, y + 1, com.mcmacros.ui.McTheme.LINE);
        drawContext.fill(x, y + height - 2, x + width, y + height - 1, com.mcmacros.ui.McTheme.LINE);
        drawContext.fill(x, y + height - 1, x + width, y + height, com.mcmacros.ui.McTheme.LINE);
        drawContext.fill(x, y + 1, x + 1, y + height - 1, com.mcmacros.ui.McTheme.LINE);
        drawContext.fill(x + width - 1, y + 1, x + width, y + height - 1, com.mcmacros.ui.McTheme.LINE);
        int w = this.width - 12;

        drawContext.fill(x + (w / 12), y + 1, x + (w / 12) + 1, y + height - 1, com.mcmacros.ui.McTheme.LINE);
        drawContext.fill(x + (w / 4), y + 1, x + (w / 4) + 1, y + height - 1, com.mcmacros.ui.McTheme.LINE);
        drawContext.fill(x + width - 14, y + 1, x + width - 13, y + height - 1, com.mcmacros.ui.McTheme.LINE);
    }

}
