package me.m56738.easyarmorstands.api.editor.button;

import net.kyori.adventure.text.Component;

/**
 * Decides what happens when the player interacts with a button.
 *
 * @see me.m56738.easyarmorstands.api.editor.context.InteractiveDrawContext#button
 */
public interface ButtonHandler {
    /**
     * Called every tick while the player is looking at the button, to add the inputs which are available for it.
     */
    void onUpdate(ButtonHandlerContext context);

    /**
     * The name which is shown while the player is looking at the button.
     */
    Component getName();

    /**
     * Whether the button is shown as selected.
     *
     * @see me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext#isSelected()
     */
    default boolean isSelected() {
        return false;
    }
}
