package com.mcmacros.macro.client.gui.screens;

import com.mcmacros.doclet.DocletIgnore;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.mcmacros.macro.client.McMacrosClient;
import com.mcmacros.macro.client.feature.MacroEntry;
import com.mcmacros.macro.client.feature.McServices;
import com.mcmacros.macro.client.gui.overlays.AboutOverlay;
import com.mcmacros.macro.client.gui.overlays.EventChooser;
import com.mcmacros.macro.client.gui.overlays.TextOverlay;
import com.mcmacros.macro.client.gui.settings.SettingsOverlay;
import com.mcmacros.macro.client.util.GuiCompat;
import com.mcmacros.macro.core.config.ScriptTrigger;
import com.mcmacros.macro.core.service.ServiceTrigger;
import com.mcmacros.ui.BaseScreen;
import com.mcmacros.ui.McTheme;
import com.mcmacros.ui.elements.PaintButton;
import com.mcmacros.ui.elements.TextInput;
import com.mcmacros.ui.overlays.ConfirmOverlay;
import com.mcmacros.ui.overlays.TextPrompt;
import com.google.common.collect.ImmutableList;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

//? if >1.21.8 {
/*import net.minecraft.client.input.KeyEvent;
*///?}

/**
 * The McMacros main screen: every macro as a card on the left, and the selected macro's details and
 * settings on the right. Opened with the menu key (K by default).
 */
@DocletIgnore
public class McMacrosScreen extends BaseScreen {
    // Colours of the McMacros design
    static final int C_PRIMARY = 0xFF145184, C_PRIMARY_HI = 0xFF1A66A6, C_PRIMARY_LINE = 0xFF4CBBFF, C_PRIMARY_TEXT = 0xFFE9F7FF;
    static final int C_REC = 0xFF4A1D1B, C_REC_HI = 0xFF5E2522, C_REC_LINE = 0xFFE0533F, C_REC_TEXT = 0xFFFFE4DE;
    static final int C_CARD = 0xF00B1C2D, C_CARD_SEL = 0xF010304B, C_CARD_LINE = 0xFF1F4F78, C_CARD_LINE_HI = 0xFF2C7FC0;
    static final int C_ON = 0xFF2BD4AE, C_ON_DIM = 0xFF0F3B37, C_OFF = 0xFF3A5266, C_OFF_KNOB = 0xFF4A6780, C_OFF_LINE = 0xFF2C4A63, C_OFF_FILL = 0xFF0A1826;
    static final int C_TIME = 0xFF7FE8CF, C_TEXT = 0xFFE6F5FF, C_DIM = 0xFF8FB1C9, C_SUB = 0xFFA9C9DF;
    static final int C_BADGE = 0xFF0A2236, C_BADGE_LINE = 0xFF2C6EA3, C_BADGE_TEXT = 0xFFBFE4FF;
    static final int C_PANEL = 0xF00C1F31, C_PANEL_LINE = 0xFF2C7FC0;
    static final int C_HEADER = 0xF0081626, C_HEADER_LINE = 0xFF1F4F78;

    private static String search = "";
    private static int scroll = 0;
    private static MacroEntry selected;

    private final List<MacroEntry> shown = new ArrayList<>();
    private int listX1, listX2, panelX1, panelX2, cardsY, cardH = 30, cardGap = 4, visibleCards;
    private TextInput searchInput;
    /** Waiting for the new toggle key of this service, or null. */
    private String capturingFor;

    /** Selects this macro the next time the list is shown, e.g. right after it was made. */
    public static void select(MacroEntry entry) {
        selected = entry;
        search = "";
    }

    public McMacrosScreen(Screen parent) {
        super(Component.translatable("mcmacros.title"), parent);
    }

    // ----------------------------------------------------------------- layout

    @Override
    protected void init() {
        super.init();
        Font font = this.font;
        int pad = 8;
        int panelW = Math.max(150, Math.min(230, width * 30 / 100));
        panelX2 = width - pad;
        panelX1 = panelX2 - panelW;
        listX1 = pad;
        listX2 = panelX1 - pad;

        // header buttons (right)
        int hx = width - 4;
        Component aboutText = Component.translatable("mcmacros.about");
        int aw = font.width(aboutText) + 12;
        hx -= aw;
        addRenderableWidget(styled(hx, 4, aw, 14, aboutText, b -> openOverlay(new AboutOverlay(width / 4, height / 4, width / 2, height / 2, font, this)), Style.SECONDARY));
        Component settingsText = Component.translatable("mcmacros.settings");
        int sw = font.width(settingsText) + 12;
        hx -= sw + 4;
        addRenderableWidget(styled(hx, 4, sw, 14, settingsText, b -> openOverlay(new SettingsOverlay(width / 4, height / 4, width / 2, height / 2, font, this)), Style.SECONDARY));
        Component scriptsText = Component.translatable("mcmacros.scripts");
        int rw = font.width(scriptsText) + 12;
        hx -= rw + 4;
        addRenderableWidget(styled(hx, 4, rw, 14, scriptsText, b -> GuiCompat.setScreen(minecraft, new CancelScreen(this)), Style.SECONDARY));

        // toolbar
        int ty = 30;
        Component newText = Component.translatable("mcmacros.new");
        int nw = font.width(newText) + 18;
        addRenderableWidget(styled(listX1, ty, nw, 16, newText, b -> GuiCompat.setScreen(minecraft, new NewMacroScreen(this)), Style.PRIMARY));
        Component recText = Component.translatable("mcmacros.record");
        int recW = font.width(recText) + 18;
        addRenderableWidget(styled(listX1 + nw + 6, ty, recW, 16, recText, b -> openOverlay(new TextOverlay(width / 4, height / 3, width / 2, height / 3, font, this, Component.translatable("mcmacros.record.soon"))), Style.RECORD));
        int searchW = Math.max(60, Math.min(140, listX2 - (listX1 + nw + recW + 12) - 36));
        searchInput = addRenderableWidget(new TextInput(listX2 - searchW, ty, searchW, 16, font, C_OFF_FILL, C_CARD_LINE, C_PRIMARY, C_TEXT, search, null, s -> {
            search = s;
            scroll = 0;
            layoutCards();
        }));

        cardsY = ty + 24;
        visibleCards = Math.max(1, (height - 8 - cardsY + cardGap) / (cardH + cardGap));
        layoutCards();
    }

    /** Rebuilds the card buttons and the detail panel for the current filter, scroll and selection. */
    private void layoutCards() {
        // remove previous card and panel widgets
        for (GuiEventListener w : ImmutableList.copyOf(children())) {
            if (w instanceof PaintButton pb && pb.getMessage() == CARD_TAG) removeWidget(w);
        }
        shown.clear();
        for (MacroEntry e : MacroEntry.all()) if (e.matches(search)) shown.add(e);
        if (selected != null) {
            MacroEntry fresh = null;
            for (MacroEntry e : MacroEntry.all()) if (e.sameAs(selected)) fresh = e;
            selected = fresh;
        }
        if (selected == null && !shown.isEmpty()) selected = shown.get(0);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, shown.size() - visibleCards)));

        for (int i = 0; i < visibleCards && scroll + i < shown.size(); i++) {
            MacroEntry e = shown.get(scroll + i);
            int y = cardsY + i * (cardH + cardGap);
            // The switch sits on top of the card. It is added first so it gets the click before the card does,
            // and drawn by the card's painter so the card does not paint over it.
            int sx = listX2 - 30;
            PaintButton sw = new PaintButton(sx, y + cardH / 2 - 5, 22, 10, font, CARD_TAG, b -> e.toggle(), (g, b, hover) -> {});
            addTagged(sw);
            addTagged(new PaintButton(listX1, y, listX2 - listX1, cardH, font, CARD_TAG, b -> {
                selected = e;
                capturingFor = null;
                layoutCards();
            }, (g, b, hover) -> {
                paintCard(g, b, e, hover && !sw.isHovered());
                paintSwitch(g, sw.getX(), sw.getY(), e.isOn(), sw.isHovered());
            }));
        }
        layoutPanel();
    }

    /** The detail panel widgets for the selected macro. */
    private void layoutPanel() {
        MacroEntry e = selected;
        if (e == null) return;
        int x1 = panelX1 + 12, x2 = panelX2 - 12;
        int y = cardsY - 24 + 10;
        // title (click to rename a service)
        addTagged(new PaintButton(x1, y, x2 - x1, 12, font, CARD_TAG, b -> {
            if (e.kind != MacroEntry.Kind.SERVICE) return;
            openOverlay(new TextPrompt(width / 4, height / 4, width / 2, height / 2, font, Component.translatable("mcmacros.servicerename.prompt"), e.service, this, name -> {
                if (McMacrosClient.clientCore.services.renameService(e.service, name)) {
                    McMacrosClient.clientCore.services.save();
                    selected = null;
                    for (MacroEntry n : MacroEntry.all()) if (n.kind == MacroEntry.Kind.SERVICE && n.service.equals(name)) selected = n;
                    layoutCards();
                }
            }));
        }, (g, b, hover) -> {
            square(g, b.getX(), b.getY() + 2, e.isOn());
            Component title = Component.literal(trim(e.name(), b.getWidth() - 12)).withStyle(ChatFormatting.BOLD);
            g.drawString(font, title, b.getX() + 10, b.getY() + 2, hover && e.kind == MacroEntry.Kind.SERVICE ? C_PRIMARY_LINE : C_TEXT, false);
        }));
        y += 20;
        int labelW = 60;
        y = row(x1, x2, y, labelW, Component.translatable("mcmacros.detail.file"), () -> Component.literal(e.fileName()), C_TEXT, null);
        y = row(x1, x2, y, labelW, Component.translatable("mcmacros.detail.how"), () -> e.kind == MacroEntry.Kind.EVENT
                ? Component.translatable("mcmacros.new.how.event") : e.howItStarts(), C_TEXT, null);
        if (e.kind == MacroEntry.Kind.SERVICE) {
            y = row(x1, x2, y, labelW, Component.translatable("mcmacros.detail.key"), () -> e.service.equals(capturingFor)
                    ? Component.translatable("mcmacros.presskey") : Component.literal(e.keyLabel()), C_TEXT, b -> {
                capturingFor = e.service;
            });
            y = row(x1, x2, y, labelW, Component.translatable("mcmacros.detail.time"), () -> Component.literal(e.isOn() ? e.runningTime() : "—"), C_TIME, null);
        } else {
            y = row(x1, x2, y, labelW, Component.translatable("mcmacros.detail.event"), () -> MacroEntry.eventName(e.trigger.event), C_TEXT, b -> {
                openOverlay(new EventChooser(width / 4, height / 6, width / 2, height * 2 / 3, font, e.trigger.event, this, ev -> {
                    McMacrosClient.clientCore.eventRegistry.removeScriptTrigger(e.trigger);
                    e.trigger.event = ev;
                    McMacrosClient.clientCore.eventRegistry.addScriptTrigger(e.trigger);
                    McMacrosClient.clientCore.profile.saveProfile();
                    layoutCards();
                }));
            });
        }
        y += 6;
        int sepY = y;
        addTagged(new PaintButton(x1, sepY, x2 - x1, 1, font, CARD_TAG, null, (g, b, h) -> g.fill(b.getX(), b.getY(), b.getX() + b.getWidth(), b.getY() + 1, C_CARD_LINE)));
        y += 10;
        if (e.kind == MacroEntry.Kind.SERVICE) {
            ServiceTrigger t = e.serviceTrigger();
            y = check(x1, x2, y, Component.translatable("mcmacros.option.resume"), t::isResumeOnJoin, () -> {
                t.resumeOnJoin = !t.isResumeOnJoin();
                McMacrosClient.clientCore.services.save();
            });
            y = check(x1, x2, y, Component.translatable("mcmacros.option.hud"), t::isShowInHud, () -> {
                t.showInHud = !t.isShowInHud();
                McMacrosClient.clientCore.services.save();
            });
            y = check(x1, x2, y, Component.translatable("mcmacros.option.autostart"), () -> McMacrosClient.clientCore.services.isEnabled(e.service), () -> {
                if (McMacrosClient.clientCore.services.isEnabled(e.service)) McMacrosClient.clientCore.services.disableService(e.service);
                else McMacrosClient.clientCore.services.enableService(e.service);
                McMacrosClient.clientCore.services.save();
            });
        } else {
            y = check(x1, x2, y, Component.translatable("mcmacros.option.enabled"), () -> e.trigger.enabled, e::toggle);
        }

        // bottom buttons
        int by = height - 8 - 12 - 16;
        int bw = (x2 - x1 - 8) / 3;
        addTagged(styled(x1, by, bw, 16, Component.translatable("mcmacros.action.edit"), b -> openEditor(this, e.file()), Style.SECONDARY));
        addTagged(new PaintButton(x1 + bw + 4, by, bw, 16, font, CARD_TAG, b -> e.toggle(), (g, b, hover) -> {
            boolean on = e.isOn();
            Component label = Component.translatable(e.kind == MacroEntry.Kind.SERVICE
                    ? (on ? "mcmacros.action.stop" : "mcmacros.action.start")
                    : (on ? "mcmacros.action.off" : "mcmacros.action.on"));
            Style s = on ? Style.STOP : Style.START;
            paintStyled(g, b, label, s, hover);
        }));
        addTagged(styled(x1 + (bw + 4) * 2, by, x2 - x1 - (bw + 4) * 2, 16, Component.translatable("mcmacros.action.delete"), b -> {
            openOverlay(new ConfirmOverlay(width / 4, height / 3, width / 2, height / 3, font, Component.translatable("mcmacros.delete.confirm", e.name()), this, c -> {
                e.delete();
                selected = null;
                layoutCards();
            }));
        }, Style.DELETE));
    }

    /** A label/value row; the value is clickable when {@code onClick} is given. Returns the next row's y. */
    private int row(int x1, int x2, int y, int labelW, Component label, Supplier<Component> value, int valueColor, java.util.function.Consumer<com.mcmacros.ui.elements.Button> onClick) {
        addTagged(new PaintButton(x1, y, x2 - x1, 12, font, CARD_TAG, onClick, (g, b, hover) -> {
            g.drawString(font, label, b.getX(), b.getY() + 2, C_DIM, false);
            Component v = value.get();
            String text = trim(v.getString(), b.getWidth() - labelW - (onClick != null ? 14 : 0));
            int color = onClick != null && hover ? C_PRIMARY_LINE : valueColor;
            g.drawString(font, text, b.getX() + labelW, b.getY() + 2, color, false);
            if (onClick != null) {
                int ex = b.getX() + b.getWidth() - 10;
                g.drawString(font, "✎", ex, b.getY() + 2, hover ? C_PRIMARY_LINE : C_DIM, false);
            }
        }));
        return y + 16;
    }

    /** A check box row. Returns the next row's y. */
    private int check(int x1, int x2, int y, Component label, BooleanSupplier value, Runnable toggle) {
        addTagged(new PaintButton(x1, y, x2 - x1, 12, font, CARD_TAG, b -> toggle.run(), (g, b, hover) -> {
            boolean on = value.getAsBoolean();
            int bx = b.getX(), by = b.getY() + 1;
            g.fill(bx, by, bx + 10, by + 10, on ? 0xFF3FB4FF : 0xFF0A1826);
            McTheme.outlineCut(g, bx, by, bx + 10, by + 10, 0, hover ? C_PRIMARY_LINE : 0xFF3FB4FF);
            if (on) drawCheck(g, bx, by);
            g.drawString(font, label, bx + 16, b.getY() + 2, hover ? C_PRIMARY_LINE : C_TEXT, false);
        }));
        return y + 16;
    }

    private static void drawCheck(GuiGraphics g, int x, int y) {
        int c = 0xFF04131F;
        // short stroke down-right, then long stroke up-right
        g.fill(x + 2, y + 5, x + 3, y + 6, c);
        g.fill(x + 3, y + 6, x + 4, y + 7, c);
        g.fill(x + 4, y + 7, x + 5, y + 8, c);
        g.fill(x + 5, y + 6, x + 6, y + 7, c);
        g.fill(x + 6, y + 5, x + 7, y + 6, c);
        g.fill(x + 7, y + 4, x + 8, y + 5, c);
        g.fill(x + 8, y + 3, x + 9, y + 4, c);
    }

    // ----------------------------------------------------------------- styled buttons

    enum Style {
        PRIMARY(C_PRIMARY, C_PRIMARY_HI, C_PRIMARY_LINE, C_PRIMARY_TEXT, true),
        RECORD(C_REC, C_REC_HI, C_REC_LINE, C_REC_TEXT, true),
        SECONDARY(0xFF12304A, 0xFF184266, 0xFF2C6EA3, 0xFFD7ECFA, false),
        START(C_ON_DIM, 0xFF145449, C_ON, 0xFFCFFFF2, false),
        STOP(0xFF3E1A1A, 0xFF552424, 0xFFC9533F, C_REC_TEXT, false),
        DELETE(0xFF35121F, 0xFF4A1A2C, 0xFFB2405C, 0xFFFFD9E3, false);

        final int fill, hover, line, text;
        final boolean cut;

        Style(int fill, int hover, int line, int text, boolean cut) {
            this.fill = fill;
            this.hover = hover;
            this.line = line;
            this.text = text;
            this.cut = cut;
        }
    }

    private PaintButton styled(int x, int y, int w, int h, Component label, java.util.function.Consumer<com.mcmacros.ui.elements.Button> onPress, Style style) {
        return new PaintButton(x, y, w, h, font, label, onPress, (g, b, hover) -> paintStyled(g, b, label, style, hover));
    }

    private void paintStyled(GuiGraphics g, PaintButton b, Component label, Style s, boolean hover) {
        int x1 = b.getX(), y1 = b.getY(), x2 = x1 + b.getWidth(), y2 = y1 + b.getHeight();
        int cut = s.cut ? 4 : 2;
        McTheme.fillCorners(g, x1, y1, x2, y2, cut, true, false, false, true, hover ? s.hover : s.fill);
        McTheme.outlineCorners(g, x1, y1, x2, y2, cut, true, false, false, true, hover ? McTheme.LINE_BRIGHT : s.line);
        Component bold = label.copy().withStyle(ChatFormatting.BOLD);
        Component shown = font.width(bold) <= b.getWidth() - 4 ? bold : label;
        g.drawString(font, shown, x1 + (b.getWidth() - font.width(shown)) / 2, y1 + (b.getHeight() - 8) / 2, s.text, false);
    }

    // ----------------------------------------------------------------- painting

    /** Marks widgets that belong to the card list or the detail panel, so they can be rebuilt together. */
    private static final Component CARD_TAG = Component.empty();

    private void addTagged(PaintButton b) {
        b.setMessage(CARD_TAG);
        addRenderableWidget(b);
    }

    private void paintCard(GuiGraphics g, PaintButton b, MacroEntry e, boolean hover) {
        boolean sel = e.sameAs(selected);
        int x1 = b.getX(), y1 = b.getY(), x2 = x1 + b.getWidth(), y2 = y1 + b.getHeight();
        McTheme.card(g, x1, y1, x2, y2, 6, sel ? C_CARD_SEL : C_CARD, sel ? C_PRIMARY_LINE : hover ? C_CARD_LINE_HI : C_CARD_LINE);
        int w = x2 - x1;
        square(g, x1 + 10, y1 + (y2 - y1) / 2 - 2, e.isOn());
        int textX = x1 + 22;
        int nameW = (int) (w * 0.38) - 22;
        g.drawString(font, Component.literal(trim(e.name(), nameW)).withStyle(ChatFormatting.BOLD), textX, y1 + 6, C_TEXT, false);
        g.drawString(font, trim(e.fileName(), nameW), textX, y1 + 17, C_DIM, false);

        int howX = x1 + (int) (w * 0.40);
        int keyX = x1 + (int) (w * 0.64);
        int statusX = keyX + 30;
        int switchX = x2 - 30;
        if (w >= 260) {
            g.drawString(font, trim(e.howItStarts().getString(), keyX - howX - 6), howX, y1 + 11, C_SUB, false);
        }
        // key badge
        String key = trim(e.keyLabel(), 30);
        int kw = Math.max(18, font.width(key) + 8);
        g.fill(keyX, y1 + 8, keyX + kw, y2 - 8, C_BADGE);
        McTheme.outlineCut(g, keyX, y1 + 8, keyX + kw, y2 - 8, 0, C_BADGE_LINE);
        g.drawString(font, key, keyX + (kw - font.width(key)) / 2, y1 + 11, C_BADGE_TEXT, false);
        statusX = Math.max(statusX, keyX + kw + 6);
        // status
        Component status = e.status();
        g.drawString(font, trim(status.getString(), switchX - statusX - 4), statusX, y1 + 11, e.isOn() && e.kind == MacroEntry.Kind.SERVICE ? C_TIME : C_DIM, false);
    }

    private static void square(GuiGraphics g, int x, int y, boolean on) {
        if (on) g.fill(x - 1, y - 1, x + 6, y + 6, 0x552BD4AE);
        g.fill(x, y, x + 5, y + 5, on ? C_ON : C_OFF);
    }

    private static void paintSwitch(GuiGraphics g, int x, int y, boolean on, boolean hover) {
        g.fill(x, y, x + 22, y + 10, on ? C_ON_DIM : C_OFF_FILL);
        McTheme.outlineCut(g, x, y, x + 22, y + 10, 0, hover ? McTheme.LINE_BRIGHT : on ? C_ON : C_OFF_LINE);
        int kx = on ? x + 13 : x + 3;
        g.fill(kx, y + 2, kx + 6, y + 8, on ? C_ON : C_OFF_KNOB);
    }

    private String trim(String s, int maxW) {
        if (maxW <= 6) return "";
        if (font.width(s) <= maxW) return s;
        return font.plainSubstrByWidth(s, maxW - font.width("…")) + "…";
    }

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
        // header
        g.fill(0, 0, width, 22, C_HEADER);
        g.fill(0, 22, width, 23, C_HEADER_LINE);
        g.drawString(font, Component.literal("McMacros").withStyle(ChatFormatting.BOLD), 10, 7, McTheme.ACCENT, false);
        int running = 0;
        List<MacroEntry> all = MacroEntry.all();
        for (MacroEntry e : all) if (e.kind == MacroEntry.Kind.SERVICE && e.isOn()) running++;
        Component count = Component.translatable("mcmacros.count", running, all.size());
        int cx = width / 2 - font.width(count) / 2;
        square(g, cx - 10, 9, running > 0);
        g.drawString(font, count, cx, 7, C_DIM, false);

        // search label
        Component searchLabel = Component.translatable("mcmacros.search");
        if (searchInput != null) {
            g.drawString(font, searchLabel, searchInput.getX() - font.width(searchLabel) - 6, searchInput.getY() + 4, C_DIM, false);
        }

        // side panel background
        McTheme.sidePanel(g, panelX1, cardsY - 24, panelX2, height - 8, 10, C_PANEL, C_PANEL_LINE);

        if (shown.isEmpty()) {
            Component empty = Component.translatable(search.isBlank() ? "mcmacros.empty" : "mcmacros.empty.search");
            g.drawString(font, empty, listX1 + (listX2 - listX1 - font.width(empty)) / 2, cardsY + 20, C_DIM, false);
        }
        if (selected == null) {
            Component none = Component.translatable("mcmacros.detail.none");
            g.drawString(font, none, panelX1 + 12, cardsY, C_DIM, false);
        }
        // scroll hint
        if (shown.size() > visibleCards) {
            int total = shown.size();
            int trackY1 = cardsY, trackY2 = cardsY + visibleCards * (cardH + cardGap) - cardGap;
            int barH = Math.max(10, (trackY2 - trackY1) * visibleCards / total);
            int barY = trackY1 + (trackY2 - trackY1 - barH) * scroll / Math.max(1, total - visibleCards);
            g.fill(listX2 + 3, trackY1, listX2 + 4, trackY2, C_CARD_LINE);
            g.fill(listX2 + 2, barY, listX2 + 5, barY + barH, C_PRIMARY_LINE);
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

    // ----------------------------------------------------------------- input

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horiz, double vert) {
        if (overlay == null && mouseX < listX2 + 6 && shown.size() > visibleCards) {
            int before = scroll;
            scroll = Math.max(0, Math.min(shown.size() - visibleCards, scroll - (int) Math.signum(vert)));
            if (scroll != before) layoutCards();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horiz, vert);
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
        if (capturingFor != null) {
            ServiceTrigger t = McMacrosClient.clientCore.services.getTrigger(capturingFor);
            capturingFor = null;
            if (t != null) {
                boolean clear = keyCode == InputConstants.KEY_DELETE || keyCode == InputConstants.KEY_BACKSPACE;
                t.toggleKey = clear ? null : keyName;
                McMacrosClient.clientCore.services.save();
            }
            return true;
        }
        //? if >1.21.8 {
        /*return super.keyReleased(keyEvent);
        *///?} else {
        return super.keyReleased(keyCode, scanCode, modifiers);
        //?}
    }

    /** Opens a script in the configured external editor, or in the built-in editor. */
    public static void openEditor(Screen parent, java.io.File file) {
        MacroScreen.openEditor(parent, file);
    }

    @Override
    public void onClose() {
        McMacrosClient.clientCore.services.save();
        McMacrosClient.clientCore.profile.saveProfile();
        super.onClose();
    }
}
