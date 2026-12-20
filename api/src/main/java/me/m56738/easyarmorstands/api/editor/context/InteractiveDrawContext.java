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
     * Adds a button. If the player looks at it, the inputs of its handler are added at this point, so the order of
     * buttons and inputs determines which input handles a click.
     */
    void button(Button button, ButtonHandler handler);
}
