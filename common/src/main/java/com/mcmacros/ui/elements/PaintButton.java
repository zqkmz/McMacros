package com.mcmacros.ui.elements;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * A clickable area that draws itself with a custom painter. McMacros screens use it for cards, switches,
 * check boxes and styled buttons, so each look is a few lines of drawing code while clicks, hovering and
 * keyboard focus keep working like any other button.
 *
 * <p>Example: {@code new PaintButton(x, y, 40, 12, font, Component.literal("OK"), b -> save(), (g, b, hover) -> ...)}</p>
 */
public class PaintButton extends Button {
    /** Draws a {@link PaintButton}; {@code hover} is true while the mouse is over it. */
    public interface Painter {
        void paint(GuiGraphics g, PaintButton button, boolean hover);
    }

    public Painter painter;

    public PaintButton(int x, int y, int width, int height, Font font, Component message, Consumer<Button> onPress, Painter painter) {
        super(x, y, width, height, font, 0, 0, 0, 0xFFFFFFFF, message, onPress);
        this.painter = painter;
    }

    public Font font() {
        return textRenderer;
    }

    @Override
    //? if >=26.1 {
    /*public void extractContents(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, float delta) {
    *///? } else if >=1.21.11 {
    /*public void renderContents(GuiGraphics drawContext, int mouseX, int mouseY, float delta) {
    *///? } else {
    public void renderWidget(GuiGraphics drawContext, int mouseX, int mouseY, float delta) {
    //? }
        if (!this.visible || painter == null) return;
        hovering = this.active && mouseX >= getX() && mouseX < getX() + width && mouseY >= getY() && mouseY < getY() + height || forceHover;
        painter.paint(drawContext, this, hovering);
    }
}
