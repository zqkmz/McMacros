package com.mcmacros.macro.client.access;

import com.mcmacros.macro.client.util.InputCompat;

//? if >=26.1 {
/*import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
*///?}
import net.minecraft.client.gui.GuiGraphics;
import com.mcmacros.doclet.DocletIgnore;

@DocletIgnore
public interface IScreenInternal {
    void mcmacros_render(GuiGraphics drawContext, int mouseX, int mouseY, float delta);

    void mcmacros_mouseClicked(double mouseX, double mouseY, int button);

    void mcmacros_mouseReleased(double mouseX, double mouseY, int button);

    void mcmacros_mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY);

    void mcmacros_mouseScrolled(double mouseX, double mouseY, double horiz, double vert);

    void mcmacros_keyPressed(int keyCode, int scanCode, int modifiers);

    void mcmacros_charTyped(char chr, int modifiers);

    //? if >=26.1 {
    /*// 26.1's CharacterEvent no longer carries modifiers, so derive them from the current key
    // state (shift=1, ctrl=2, alt=4, super=8).
    static int currentModifiers() {
        Minecraft mc = Minecraft.getInstance();
        int modifiers = 0;
        if (mc.hasShiftDown()) modifiers |= 1;
        if (mc.hasControlDown()) modifiers |= 2;
        if (mc.hasAltDown()) modifiers |= 4;
        if (InputCompat.superDown(mc)) modifiers |= 8;
        return modifiers;
    }
    *///? }

}
