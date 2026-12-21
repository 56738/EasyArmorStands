package me.m56738.easyarmorstands.api.editor.context;

import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Draws shapes and adds buttons which the player can interact with.
 */
@NullMarked
@ApiStatus.NonExtendable
public interface InteractiveDrawContext extends DrawContext {
    /**
     * Adds a button for the current tick. Buttons which are not added during a tick are removed.
     * <p>
     * Each tick, every button is {@linkplain Button#intersect intersected} with the eye ray. The button with the
     * highest priority hit is focused; if several hits have the same priority, the one closest to the player wins.
     * The {@linkplain ButtonHandler#onUpdate inputs of the focused button's handler} are placed where the button was
     * added, so they take precedence over inputs which are added after it (see {@link LayerContext#input}).
     */
    void button(Button button, ButtonHandler handler);
}
