package me.m56738.easyarmorstands.api.editor.context;

import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import org.jetbrains.annotations.ApiStatus;

/**
 * Collects what an element shows in the element selection layer during the current tick.
 */
@ApiStatus.NonExtendable
public interface ElementSelectionContext extends InteractiveDrawContext {
    /**
     * Whether the player is selecting multiple elements instead of a single element.
     * Use {@link #getMultiSelectHandler()} for the element's button while this is true.
     */
    boolean isMultiSelectMode();

    /**
     * Adds the element to the multi-selection or removes it.
     */
    ButtonHandler getMultiSelectHandler();
}
