package me.m56738.easyarmorstands.api.editor.context;

import me.m56738.easyarmorstands.api.shape.ShapeColor;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Draws the shapes of a button.
 * <p>
 * Each button has its own scope: its shapes are matched separately from the shapes of its layer and of other
 * buttons. The scope is identified by the button's position in the scope it was
 * {@linkplain InteractiveDrawContext#button added} in.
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

    /**
     * The color for the button's shapes, which shows whether the button is focused or selected.
     *
     * @param defaultColor the color if the button is neither focused nor selected
     */
    default ShapeColor color(ShapeColor defaultColor) {
        if (isSelected()) {
            return isFocused() ? ShapeColor.AQUA : ShapeColor.BLUE;
        } else {
            return isFocused() ? ShapeColor.YELLOW : defaultColor;
        }
    }
}
