package me.m56738.easyarmorstands.api.editor.context;

import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Collects what an element shows in the element selection layer during the current tick.
 */
@NullMarked
@ApiStatus.NonExtendable
public interface ElementSelectionContext extends InteractiveDrawContext {
    /**
     * Whether the player is selecting a group of elements instead of a single element.
     * Use {@link #getGroupHandler()} for the element's button while this is true.
     */
    boolean isGroupMode();

    /**
     * Adds the element to the group or removes it.
     */
    ButtonHandler getGroupHandler();
}
