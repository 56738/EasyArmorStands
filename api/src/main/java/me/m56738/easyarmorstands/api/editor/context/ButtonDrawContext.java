package me.m56738.easyarmorstands.api.editor.context;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Draws the shapes of a button.
 * <p>
 * Each button has its own scope: its shapes are matched separately from the shapes of its layer and of other
 * buttons. The scope is identified by the button's position in the scope it was added in, see
 * {@link InteractiveDrawContext#button}.
 */
@NullMarked
@ApiStatus.NonExtendable
public interface ButtonDrawContext extends DrawContext {
    /**
     * Whether the player is looking at this button.
     */
    boolean isFocused();

    /**
     * Whether the button's handler reports it as selected.
     *
     * @see me.m56738.easyarmorstands.api.editor.button.ButtonHandler#isSelected()
     */
    boolean isSelected();
}
