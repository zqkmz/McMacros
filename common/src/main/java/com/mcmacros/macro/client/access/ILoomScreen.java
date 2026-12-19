package com.mcmacros.macro.client.access;

/**
 * Mixin-backed access to a loom screen's stored pattern-list display state, used by loom pattern selection.
 * This is an access interface, not a global library or a type to construct directly.
 * <pre>
 * if (Player.getPlayer()) {
 *   const inv = Player.openInventory();
 *   const screen = inv.getRawContainer();
 *   if (screen) {
 *     if (typeof screen.mcmacros_canApplyDyePattern === "function") {
 *       Chat.log(screen.mcmacros_canApplyDyePattern());
 *     }
 *   }
 * }
 * </pre>
 */
public interface ILoomScreen {

    /**
     * Reports whether the loom screen's pattern list is displayed.
     * @return {@code true} when the pattern list is displayed; {@code false} otherwise
     */
    boolean mcmacros_canApplyDyePattern();

}
