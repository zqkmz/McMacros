package com.mcmacros.macro.client.gui.screens;

import com.mcmacros.macro.client.util.GuiCompat;
import com.google.common.collect.ImmutableList;
import com.mcmacros.doclet.DocletIgnore;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.config.ClientConfigV2;
import com.mcmacros.macro.client.gui.containers.MacroContainer;
import com.mcmacros.macro.client.gui.containers.MacroListTopbar;
import com.mcmacros.macro.client.gui.overlays.AboutOverlay;
import com.mcmacros.macro.client.gui.overlays.EventChooser;
import com.mcmacros.macro.client.gui.overlays.FileChooser;
import com.mcmacros.macro.client.gui.settings.SettingsOverlay;
import com.mcmacros.macro.core.config.ScriptTrigger;
import com.mcmacros.ui.BaseScreen;
import com.mcmacros.ui.containers.MultiElementContainer;
import com.mcmacros.ui.elements.Button;
import com.mcmacros.ui.elements.Scrollbar;
import com.mcmacros.ui.overlays.ConfirmOverlay;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@DocletIgnore
public class MacroScreen extends BaseScreen {
    protected MultiElementContainer<MacroScreen> topbar;
    protected Scrollbar macroScroll;
    protected List<MultiElementContainer<MacroScreen>> macros = new ArrayList<>();
    protected int topScroll;
    protected Button keyScreen;
    protected Button eventScreen;
    protected Button serviceScreen;
    protected Button runningBtn;
    protected Button aboutBtn;

    public MacroScreen(Screen parent) {
        super(Component.translatable("mcmacros.title"), parent);
    }

    @Override
    protected void init() {
        super.init();
        macros.clear();
        keyScreen = this.addRenderableWidget(new Button(0, 0, this.width / 6 - 1, 20, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("mcmacros.keys"), btn -> {
            assert minecraft != null;
            if (GuiCompat.screen(minecraft).getClass() != KeyMacrosScreen.class) {
                GuiCompat.setScreen(minecraft, new KeyMacrosScreen(this));
            }
        }));

        eventScreen = this.addRenderableWidget(new Button(this.width / 6 + 1, 0, this.width / 6 - 1, 20, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("mcmacros.events"), btn -> {
            assert minecraft != null;
            if (GuiCompat.screen(minecraft).getClass() != EventMacrosScreen.class) {
                GuiCompat.setScreen(minecraft, new EventMacrosScreen(this));
            }
        }));

        serviceScreen = this.addRenderableWidget(new Button(2 * this.width / 6 + 2, 0, this.width / 6 - 1, 20, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("mcmacros.services"), btn -> {
            assert minecraft != null;
            if (GuiCompat.screen(minecraft).getClass() != ServiceScreen.class) {
                GuiCompat.setScreen(minecraft, new ServiceScreen(this));
            }
        }));

        this.addRenderableWidget(new Button(this.width * 5 / 6 + 1, 0, this.width / 6 - 1, 20, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("mcmacros.settings"), (btn) -> {
            openOverlay(new SettingsOverlay(this.width / 4, this.height / 4, this.width / 2, this.height / 2, font, this));
        }));

        if (servicesOnly()) {
            // McMacros only uses services: the key and event lists are hidden.
            for (Button tab : new Button[]{keyScreen, eventScreen, serviceScreen}) {
                tab.visible = false;
                tab.active = false;
            }
        }

        topbar = createTopbar();

        topScroll = 40;
        macroScroll = this.addRenderableWidget(new Scrollbar(this.width * 23 / 24 - 4, 50, 8, this.height - 75, 0, 0xFF000000, 0xFFFFFFFF, 2, this::onScrollbar));

        runningBtn = this.addRenderableWidget(new Button(0, this.height - 12, this.width / 12, 12, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("mcmacros.running"), (btn) -> {
            assert minecraft != null;
            GuiCompat.setScreen(minecraft, new CancelScreen(this));
        }));

        aboutBtn = this.addRenderableWidget(new Button(this.width * 11 / 12, this.height - 12, this.width / 12, 12, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("mcmacros.about"), (btn) -> this.openOverlay(new AboutOverlay(this.width / 4, this.height / 4, this.width / 2, this.height / 2, font, this))));
    }

    /** McMacros shows only the service list; screens that return true hide the key and event tabs. */
    protected boolean servicesOnly() {
        return false;
    }

    protected MultiElementContainer<MacroScreen> createTopbar() {
        return new MacroListTopbar(this, this.width / 12, 25, this.width * 5 / 6, 14, this.font, ScriptTrigger.TriggerType.KEY_RISING);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horiz, double vert) {
        if (overlay == null) {
            // TODO: This doesn't make sense? Why would we trigger a drag event when we scrolL??
            //  If this is *really* what we want, we'll need to make a fake event
            //  Later note: I believe this is how scrolling is done in the editor?
            //? if <=1.21.8 {
            macroScroll.mouseDragged(mouseX, mouseY, 0, 0, -vert * 2);
            //?}
        }
        return super.mouseScrolled(mouseX, mouseY, horiz, vert);
    }

    public void addMacro(ScriptTrigger macro) {
        macros.add(new MacroContainer(this.width / 12, topScroll + macros.size() * 16, this.width * 5 / 6, 14, this.font, macro, this));
        macroScroll.setScrollPages(((macros.size() + 1) * 16) / (double) Math.max(1, this.height - 40));
    }

    public void setFile(MultiElementContainer<MacroScreen> macro) {
        ScriptTrigger m = ((MacroContainer) macro).getRawMacro();
        final File file;
        if (m.scriptFile.isAbsolute()) {
            file = m.scriptFile.toFile();
        } else {
            file = McMacrosClient.clientCore.config.macroFolder.toPath().resolve(m.scriptFile).toFile();
        }
        File dir = McMacrosClient.clientCore.config.macroFolder;
        if (!file.equals(McMacrosClient.clientCore.config.macroFolder)) {
            dir = file.getParentFile();
        }
        openOverlay(new FileChooser(width / 4, height / 4, width / 2, height / 2, this.font, dir, file, this, ((MacroContainer) macro)::setFile, this::editFile));
    }

    public void setEvent(MacroContainer macro) {
        openOverlay(new EventChooser(width / 4, height / 4, width / 2, height / 2, this.font, macro.getRawMacro().event, this, macro::setEventType));
    }

    public void runFile() {
        openOverlay(new FileChooser(width / 4, height / 4, width / 2, height / 2, this.font, McMacrosClient.clientCore.config.macroFolder, null, this, (file) -> {
            McMacrosClient.clientCore.exec(new ScriptTrigger(ScriptTrigger.TriggerType.EVENT, "", file.toPath(), true, false), null);
        }, this::editFile));
    }

    public void confirmRemoveMacro(MultiElementContainer<MacroScreen> macro) {
        openOverlay(new ConfirmOverlay(width / 2 - 100, height / 2 - 50, 200, 100, this.font, Component.translatable("mcmacros.confirmdeletemacro"), this, (conf) -> removeMacro(macro)));
    }

    public void removeMacro(MultiElementContainer<MacroScreen> macro) {
        McMacrosClient.clientCore.eventRegistry.removeScriptTrigger(((MacroContainer) macro).getRawMacro());
        for (AbstractWidget b : macro.getButtons()) {
            removeWidget(b);
        }
        macros.remove(macro);
        setMacroPos();
    }

    private void onScrollbar(double page) {
        topScroll = 40 - (int) (page * (height - 40));
        setMacroPos();
    }

    public void setMacroPos() {
        int i = 0;
        for (MultiElementContainer<MacroScreen> m : macros) {
            m.setVisible(topScroll + i * 16 >= 40);
            m.setPos(this.width / 12, topScroll + (i++) * 16, this.width * 5 / 6, 14);
        }
    }

    public void editFile(File file) {
        openEditor(this, file);
    }

    /** Opens a script in the configured external editor, or in the built-in editor with {@code parent} to return to. */
    public static void openEditor(Screen parent, File file) {
        net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
        if (file != null && file.exists() && file.isFile()) {
            if (McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).externalEditor) {
                String[] args = McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).externalEditorCommand.split("\\s+");
                for (int i = 0; i < args.length; ++i) {
                    args[i] = args[i]
                            .replace("%File", file.getAbsolutePath())
                            .replace("%MacroFolder", McMacrosClient.clientCore.config.macroFolder.getAbsolutePath())
                            .replace("%Folder", file.getParentFile().getAbsolutePath());
                    File f = file;
                    if (args[i].startsWith("%Parent")) {
                        for (int j = Integer.getInteger(args[i].replace("%Parent", "")); j > 0; --j) {
                            f = f.getParentFile();
                        }
                        args[i] = f.getAbsolutePath();
                    }
                }
                try {
                    new ProcessBuilder(args).start();
                    return;
                } catch (IOException ignored) {
                }
                if (System.getenv("PATHEXT") != null && !args[0].contains(".")) {
                    String arg0 = args[0];
                    for (String ext : System.getenv("PATHEXT").split(";")) {
                        args[0] = arg0 + ext;
                        try {
                            new ProcessBuilder(args).start();
                            return;
                        } catch (IOException ignored) {
                        }
                    }
                }
                System.out.println(System.getenv("PATH"));
                System.out.printf("Failed to run cmd '%s'", McMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).externalEditorCommand);
            }
            GuiCompat.setScreen(minecraft, new EditorScreen(parent, file));
        }
    }

    @Override
    //? if >=26.1 {
    /*public void extractRenderState(final GuiGraphicsExtractor drawContext, int mouseX, int mouseY, final float delta) {
    *///? } else {
    public void render(final GuiGraphics drawContext, int mouseX, int mouseY, final float delta) {
    //? }
        if (drawContext == null) {
            return;
        }

        //? if <=1.21.5 {
        /*this.renderBackground(drawContext, mouseX, mouseY, delta);
        *///?}

        //? if >=26.1 {
        /*topbar.extractRenderState(drawContext, mouseX, mouseY, delta);
        *///? } else {
        topbar.render(drawContext, mouseX, mouseY, delta);
        //? }

        for (GuiEventListener b : ImmutableList.copyOf(this.children())) {
            if (b instanceof Renderable) {
                //? if >=26.1 {
                /*((Renderable) b).extractRenderState(drawContext, mouseX, mouseY, delta);
                *///? } else {
                ((Renderable) b).render(drawContext, mouseX, mouseY, delta);
                //? }
            }
        }

        for (MultiElementContainer<MacroScreen> macro : ImmutableList.copyOf(this.macros)) {
            //? if >=26.1 {
            /*macro.extractRenderState(drawContext, mouseX, mouseY, delta);
            *///? } else {
            macro.render(drawContext, mouseX, mouseY, delta);
            //? }
        }
        drawContext.fill(this.width * 5 / 6 - 1, 0, this.width * 5 / 6 + 1, 20, com.mcmacros.ui.McTheme.LINE);
        drawContext.fill(0, 20, width, 22, com.mcmacros.ui.McTheme.LINE);
        if (servicesOnly()) {
            drawContext.drawString(this.font, "McMacros", 8, 6, com.mcmacros.ui.McTheme.ACCENT);
            drawContext.drawString(this.font, Component.translatable("mcmacros.subtitle"), 8 + this.font.width("McMacros") + 10, 6, com.mcmacros.ui.McTheme.TEXT_DIM);
        } else {
        drawContext.fill(this.width / 6 - 1, 0, this.width / 6 + 1, 20, com.mcmacros.ui.McTheme.LINE);
        drawContext.fill(this.width / 6 * 2, 0, this.width / 6 * 2 + 2, 20, com.mcmacros.ui.McTheme.LINE);
        drawContext.fill(this.width / 6 * 3 + 1, 0, this.width / 6 * 3 + 3, 20, com.mcmacros.ui.McTheme.LINE);
        //? if >=26.1 {
        /*drawContext.centeredText(this.font, McMacrosClient.clientCore.profile.getCurrentProfileName(), this.width * 8 / 12, 5, 0xFF7F7F7F);
        *///? } else {
        drawContext.drawCenteredString(this.font, McMacrosClient.clientCore.profile.getCurrentProfileName(), this.width * 8 / 12, 5, 0xFF7F7F7F);
        //? }
        }

        if (overlay != null) {
            //? if >=26.1 {
            /*overlay.extractRenderState(drawContext, mouseX, mouseY, delta);
            *///? } else {
            overlay.render(drawContext, mouseX, mouseY, delta);
            //? }
        }
    }

    @Override
    public void updateSettings() {
        reload();
    }

    @Override
    public void removed() {
        McMacrosClient.clientCore.profile.saveProfile();
        super.removed();
    }
}
