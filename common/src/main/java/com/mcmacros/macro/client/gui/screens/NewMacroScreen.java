package com.mcmacros.macro.client.gui.screens;

import com.mcmacros.doclet.DocletIgnore;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.feature.MacroEntry;
import com.mcmacros.macro.client.gui.overlays.EventChooser;
import com.mcmacros.macro.client.gui.overlays.FileChooser;
import com.mcmacros.macro.client.util.GuiCompat;
import com.mcmacros.macro.core.config.ScriptTrigger;
import com.mcmacros.macro.core.service.ServiceTrigger;
import com.mcmacros.ui.BaseScreen;
import com.mcmacros.ui.McTheme;
import com.mcmacros.ui.elements.PaintButton;
import com.mcmacros.ui.elements.TextInput;
import com.google.common.collect.ImmutableList;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;

//? if >1.21.8 {
/*import net.minecraft.client.input.KeyEvent;
*///?}

/**
 * Makes a new macro in three steps: the script file (new from a template, or an existing one), how it is
 * started (a key that turns it on and off, or an event), and its name and options.
 */
@DocletIgnore
public class NewMacroScreen extends BaseScreen {
    private static final String[] TEMPLATES = {"empty", "loop", "event"};

    private int step = 1;
    private boolean newFile = true;
    private String fileName = "my_macro";
    private int template = 1;
    private File existing;
    private boolean byKey = true;
    private String key = "";
    private boolean capturing = false;
    private String event = "JoinServer";
    private String name = "";
    private boolean resume = true, hud = true, autostart = false;
    private Component error;

    private int bx1, bx2, by1, by2;

    public NewMacroScreen(Screen parent) {
        super(Component.translatable("mcmacros.new.title"), parent);
    }

    @Override
    protected void init() {
        super.init();
        int w = Math.min(width - 40, 420);
        int h = Math.min(height - 30, 250);
        bx1 = (width - w) / 2;
        bx2 = bx1 + w;
        by1 = (height - h) / 2;
        by2 = by1 + h;
        int x1 = bx1 + 16, x2 = bx2 - 16;
        int y = by1 + 64;

        addRenderableWidget(new PaintButton(bx2 - 20, by1 + 8, 12, 12, font, Component.literal("x"), b -> onClose(), (g, b, hover) -> {
            McTheme.outlineCut(g, b.getX(), b.getY(), b.getX() + 12, b.getY() + 12, 0, hover ? McTheme.LINE_BRIGHT : 0xFFC9533F);
            g.drawString(font, "x", b.getX() + 4, b.getY() + 2, 0xFFFFD5CC, false);
        }));

        if (step == 1) {
            int tw = (x2 - x1 - 8) / 2;
            tile(x1, y, tw, 30, "mcmacros.new.file.new", "mcmacros.new.file.new.desc", () -> newFile, () -> newFile = true);
            tile(x1 + tw + 8, y, tw, 30, "mcmacros.new.file.existing", "mcmacros.new.file.existing.desc", () -> !newFile, () -> newFile = false);
            y += 40;
            if (newFile) {
                label(x1, y + 4, "mcmacros.new.filename");
                addRenderableWidget(new TextInput(x1 + 70, y, x2 - x1 - 70 - 20, 16, font, 0xFF0A1826, 0xFF1F4F78, 0xFF145184, 0xFFE6F5FF, fileName, null, s -> fileName = s));
                label(x2 - 16, y + 4, Component.literal(".js"));
                y += 24;
                label(x1, y + 4, "mcmacros.new.template");
                int sw = (x2 - x1 - 70 - 8) / 3;
                for (int i = 0; i < TEMPLATES.length; i++) {
                    final int idx = i;
                    tile(x1 + 70 + i * (sw + 4), y, sw, 16, "mcmacros.template." + TEMPLATES[i], null, () -> template == idx, () -> template = idx);
                }
            } else {
                addRenderableWidget(styled(x1, y, 110, 16, Component.translatable("mcmacros.new.choose"), () -> openOverlay(new FileChooser(width / 6, height / 8, width * 2 / 3, height * 3 / 4, font, McMacrosClient.clientCore.config.macroFolder, existing, this, f -> {
                    existing = f;
                    if (name.isEmpty()) name = stem(f.getName());
                    reload();
                }, f -> {}))));
                label(x1 + 118, y + 4, existing == null ? Component.translatable("mcmacros.new.nofile") : Component.literal(relative(existing)));
            }
        } else if (step == 2) {
            int tw = (x2 - x1 - 8) / 2;
            tile(x1, y, tw, 36, "mcmacros.how.toggle", "mcmacros.new.how.toggle.desc", () -> byKey, () -> byKey = true);
            tile(x1 + tw + 8, y, tw, 36, "mcmacros.new.how.event", "mcmacros.new.how.event.desc", () -> !byKey, () -> byKey = false);
            y += 48;
            if (byKey) {
                label(x1, y + 4, "mcmacros.new.key");
                addRenderableWidget(new PaintButton(x1 + 90, y, 110, 16, font, Component.empty(), b -> capturing = true, (g, b, hover) -> {
                    g.fill(b.getX(), b.getY(), b.getX() + b.getWidth(), b.getY() + b.getHeight(), 0xFF12385A);
                    McTheme.outlineCut(g, b.getX(), b.getY(), b.getX() + b.getWidth(), b.getY() + b.getHeight(), 0, hover || capturing ? McTheme.LINE_BRIGHT : 0xFF4CBBFF);
                    Component t = capturing ? Component.translatable("mcmacros.presskey")
                            : key.isEmpty() ? Component.translatable("mcmacros.key.none") : McMacrosClient.getKeyText(key);
                    g.drawString(font, t, b.getX() + (b.getWidth() - font.width(t)) / 2, b.getY() + 4, 0xFFE6F5FF, false);
                }));
                label(x1 + 208, y + 4, Component.translatable("mcmacros.new.key.hint"));
            } else {
                label(x1, y + 4, "mcmacros.new.event");
                addRenderableWidget(styled(x1 + 90, y, x2 - x1 - 90, 16, MacroEntry.eventName(event), () -> openOverlay(new EventChooser(width / 4, height / 6, width / 2, height * 2 / 3, font, event, this, ev -> {
                    event = ev;
                    reload();
                }))));
            }
        } else {
            label(x1, y + 4, "mcmacros.new.name");
            if (name.isEmpty()) name = newFile ? fileName : (existing == null ? "" : stem(existing.getName()));
            addRenderableWidget(new TextInput(x1 + 70, y, x2 - x1 - 70, 16, font, 0xFF0A1826, 0xFF1F4F78, 0xFF145184, 0xFFE6F5FF, name, null, s -> name = s));
            y += 26;
            if (byKey) {
                check(x1, y, "mcmacros.option.resume", () -> resume, () -> resume = !resume);
                check(x1, y + 16, "mcmacros.option.hud", () -> hud, () -> hud = !hud);
                check(x1, y + 32, "mcmacros.option.autostart", () -> autostart, () -> autostart = !autostart);
            } else {
                label(x1, y + 2, Component.translatable("mcmacros.new.event.summary", MacroEntry.eventName(event)));
            }
        }

        // footer
        int fy = by2 - 26;
        if (step > 1) {
            addRenderableWidget(styled(x1, fy, 70, 16, Component.translatable("mcmacros.new.back"), () -> {
                step--;
                error = null;
                reload();
            }));
        }
        Component next = Component.translatable(step < 3 ? "mcmacros.new.next" : "mcmacros.new.create");
        addRenderableWidget(new PaintButton(x2 - 90, fy, 90, 16, font, next, b -> next(), (g, b, hover) -> {
            McTheme.fillCorners(g, b.getX(), b.getY(), b.getX() + 90, b.getY() + 16, 4, true, false, false, true, hover ? 0xFF1A66A6 : 0xFF145184);
            McTheme.outlineCorners(g, b.getX(), b.getY(), b.getX() + 90, b.getY() + 16, 4, true, false, false, true, hover ? McTheme.LINE_BRIGHT : 0xFF4CBBFF);
            Component t = next.copy().withStyle(ChatFormatting.BOLD);
            g.drawString(font, t, b.getX() + (90 - font.width(t)) / 2, b.getY() + 4, 0xFFE9F7FF, false);
        }));
    }

    private void next() {
        error = null;
        if (step == 1) {
            if (newFile) {
                String n = fileName.trim();
                if (n.isEmpty() || !n.matches("[^\\\\/:*?\"<>|]+")) {
                    error = Component.translatable("mcmacros.new.error.filename");
                    return;
                }
                if (new File(McMacrosClient.clientCore.config.macroFolder, n + ".js").exists()) {
                    error = Component.translatable("mcmacros.new.error.exists");
                    return;
                }
            } else if (existing == null) {
                error = Component.translatable("mcmacros.new.error.nofile");
                return;
            }
        } else if (step == 2) {
            if (!byKey && event.isEmpty()) return;
        } else {
            create();
            return;
        }
        step++;
        reload();
    }

    private void create() {
        String macroName = name.trim();
        if (macroName.isEmpty()) {
            error = Component.translatable("mcmacros.new.error.name");
            return;
        }
        if (byKey && McMacrosClient.clientCore.services.getServices().contains(macroName)) {
            error = Component.translatable("mcmacros.new.error.nameused");
            return;
        }
        File folder = McMacrosClient.clientCore.config.macroFolder;
        File file = existing;
        if (newFile) {
            file = new File(folder, fileName.trim() + ".js");
            try {
                Files.createDirectories(file.getParentFile().toPath());
                Files.writeString(file.toPath(), templateText(macroName), StandardCharsets.UTF_8);
            } catch (IOException e) {
                error = Component.translatable("mcmacros.new.error.write");
                return;
            }
        }
        Path rel = folder.getAbsoluteFile().toPath().relativize(file.getAbsoluteFile().toPath());
        if (byKey) {
            ServiceTrigger t = new ServiceTrigger(rel, autostart);
            t.toggleKey = key.isEmpty() ? null : key;
            t.resumeOnJoin = resume;
            t.showInHud = hud;
            McMacrosClient.clientCore.services.registerService(macroName, t);
            McMacrosClient.clientCore.services.save();
            for (MacroEntry en : MacroEntry.all()) if (en.kind == MacroEntry.Kind.SERVICE && en.service.equals(macroName)) McMacrosScreen.select(en);
        } else {
            ScriptTrigger trigger = new ScriptTrigger(ScriptTrigger.TriggerType.EVENT, event, rel, true, false);
            McMacrosClient.clientCore.eventRegistry.addScriptTrigger(trigger);
            McMacrosClient.clientCore.profile.saveProfile();
            for (MacroEntry en : MacroEntry.all()) if (en.kind == MacroEntry.Kind.EVENT && en.trigger == trigger) McMacrosScreen.select(en);
        }
        onClose();
    }

    private String templateText(String macroName) {
        String t = Component.translatable("mcmacros.template." + TEMPLATES[template] + ".code", macroName).getString();
        return t.replace("\\n", "\n");
    }

    private static String stem(String n) {
        int dot = n.lastIndexOf('.');
        return dot > 0 ? n.substring(0, dot) : n;
    }

    private static String relative(File f) {
        Path base = McMacrosClient.clientCore.config.macroFolder.getAbsoluteFile().toPath();
        return base.relativize(f.getAbsoluteFile().toPath()).toString().replace('\\', '/');
    }

    // ----------------------------------------------------------------- widgets

    private void label(int x, int y, String key) {
        label(x, y, Component.translatable(key));
    }

    private void label(int x, int y, Component text) {
        addRenderableWidget(new PaintButton(x, y, Math.max(1, font.width(text)), 9, font, Component.empty(), null, (g, b, h) -> g.drawString(font, text, b.getX(), b.getY(), 0xFFA9C9DF, false)));
    }

    private void tile(int x, int y, int w, int h, String titleKey, String descKey, BooleanSupplier selected, Runnable pick) {
        addRenderableWidget(new PaintButton(x, y, w, h, font, Component.empty(), b -> {
            pick.run();
            reload();
        }, (g, b, hover) -> {
            boolean on = selected.getAsBoolean();
            McTheme.card(g, b.getX(), b.getY(), b.getX() + w, b.getY() + h, 5, on ? 0xF010304B : 0xF00B1C2D, on ? 0xFF4CBBFF : hover ? 0xFF2C7FC0 : 0xFF1F4F78);
            Component title = Component.translatable(titleKey).withStyle(ChatFormatting.BOLD);
            if (descKey == null) {
                g.drawString(font, title, b.getX() + (w - font.width(title)) / 2, b.getY() + (h - 8) / 2, on ? 0xFF8FD3FF : 0xFFE6F5FF, false);
            } else {
                g.drawString(font, title, b.getX() + 8, b.getY() + 6, on ? 0xFF8FD3FF : 0xFFE6F5FF, false);
                Component desc = Component.translatable(descKey);
                String d = font.plainSubstrByWidth(desc.getString(), w - 14);
                g.drawString(font, d, b.getX() + 8, b.getY() + 18, 0xFFA9C9DF, false);
            }
        }));
    }

    private void check(int x, int y, String key, BooleanSupplier value, Runnable toggle) {
        Component text = Component.translatable(key);
        addRenderableWidget(new PaintButton(x, y, font.width(text) + 20, 12, font, Component.empty(), b -> toggle.run(), (g, b, hover) -> {
            boolean on = value.getAsBoolean();
            int bx = b.getX(), by = b.getY() + 1;
            g.fill(bx, by, bx + 10, by + 10, on ? 0xFF3FB4FF : 0xFF0A1826);
            McTheme.outlineCut(g, bx, by, bx + 10, by + 10, 0, hover ? McTheme.LINE_BRIGHT : 0xFF3FB4FF);
            if (on) {
                int c = 0xFF04131F;
                g.fill(bx + 2, by + 5, bx + 3, by + 6, c);
                g.fill(bx + 3, by + 6, bx + 4, by + 7, c);
                g.fill(bx + 4, by + 7, bx + 5, by + 8, c);
                g.fill(bx + 5, by + 6, bx + 6, by + 7, c);
                g.fill(bx + 6, by + 5, bx + 7, by + 6, c);
                g.fill(bx + 7, by + 4, bx + 8, by + 5, c);
                g.fill(bx + 8, by + 3, bx + 9, by + 4, c);
            }
            g.drawString(font, text, bx + 16, b.getY() + 2, hover ? 0xFF4CBBFF : 0xFFE6F5FF, false);
        }));
    }

    private PaintButton styled(int x, int y, int w, int h, Component label, Runnable onPress) {
        return new PaintButton(x, y, w, h, font, label, b -> onPress.run(), (g, b, hover) -> {
            g.fill(b.getX(), b.getY(), b.getX() + w, b.getY() + h, hover ? 0xFF184266 : 0xFF12304A);
            McTheme.outlineCut(g, b.getX(), b.getY(), b.getX() + w, b.getY() + h, 2, hover ? McTheme.LINE_BRIGHT : 0xFF2C6EA3);
            String t = font.plainSubstrByWidth(label.getString(), w - 8);
            g.drawString(font, t, b.getX() + (w - font.width(t)) / 2, b.getY() + (h - 8) / 2, 0xFFD7ECFA, false);
        });
    }

    // ----------------------------------------------------------------- render & input

    @Override
    //? if >=26.1 {
    /*public void extractRenderState(final net.minecraft.client.gui.GuiGraphicsExtractor drawContext, int mouseX, int mouseY, final float delta) {
    *///? } else {
    public void render(final GuiGraphics drawContext, int mouseX, int mouseY, final float delta) {
    //? }
        //? if <=1.21.5 {
        /*this.renderBackground(drawContext, mouseX, mouseY, delta);
        *///?}
        GuiGraphics g = drawContext;
        McTheme.fillCorners(g, bx1, by1, bx2, by2, 12, true, false, false, true, 0xF80A1B2C);
        McTheme.outlineCorners(g, bx1, by1, bx2, by2, 12, true, false, false, true, 0xFF3FA8F0);
        g.drawString(font, Component.translatable("mcmacros.new.title").withStyle(ChatFormatting.BOLD), bx1 + 16, by1 + 12, 0xFFE6F5FF, false);

        // stepper
        String[] steps = {"mcmacros.new.step.file", "mcmacros.new.step.how", "mcmacros.new.step.options"};
        int sx = bx1 + 16, sy = by1 + 32, segW = (bx2 - bx1 - 32) / 3;
        for (int i = 0; i < 3; i++) {
            int n = i + 1;
            int cx = sx + i * segW;
            boolean done = n < step, cur = n == step;
            int box = done ? 0xFF2BD4AE : cur ? 0xFF4CBBFF : 0xFF2C4A63;
            if (done || cur) g.fill(cx, sy, cx + 12, sy + 12, box);
            else McTheme.outlineCut(g, cx, sy, cx + 12, sy + 12, 0, box);
            String num = done ? "✓" : String.valueOf(n);
            g.drawString(font, num, cx + (12 - font.width(num)) / 2 + 1, sy + 2, done || cur ? 0xFF04131F : 0xFF8FB1C9, false);
            Component t = Component.translatable(steps[i]);
            g.drawString(font, cur ? t.copy().withStyle(ChatFormatting.BOLD) : t, cx + 16, sy + 2, done ? 0xFF9FE9D6 : cur ? 0xFFE6F5FF : 0xFF8FB1C9, false);
            if (i < 2) {
                int lx = cx + 16 + font.width(t) + 6;
                g.fill(lx, sy + 6, cx + segW - 6, sy + 7, done ? 0xFF2BD4AE : 0xFF1F4F78);
            }
        }
        Component question = Component.translatable(step == 1 ? "mcmacros.new.q.file" : step == 2 ? "mcmacros.new.q.how" : "mcmacros.new.q.options");
        g.drawString(font, question, bx1 + 16, by1 + 48, 0xFFCFE6F7, false);
        if (error != null) {
            g.drawString(font, error, bx1 + 16, by2 - 40, 0xFFF3A08F, false);
        }

        for (GuiEventListener b : ImmutableList.copyOf(this.children())) {
            if (b instanceof Renderable r) {
                //? if >=26.1 {
                /*r.extractRenderState(drawContext, mouseX, mouseY, delta);
                *///? } else {
                r.render(drawContext, mouseX, mouseY, delta);
                //? }
            }
        }
        super.render(drawContext, mouseX, mouseY, delta);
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
        if (capturing) {
            capturing = false;
            key = keyCode == InputConstants.KEY_DELETE || keyCode == InputConstants.KEY_BACKSPACE ? "" : keyName;
            return true;
        }
        //? if >1.21.8 {
        /*return super.keyReleased(keyEvent);
        *///?} else {
        return super.keyReleased(keyCode, scanCode, modifiers);
        //?}
    }
}
