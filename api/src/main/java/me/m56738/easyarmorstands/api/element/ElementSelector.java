package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.editor.context.ElementSelectionContext;

/**
 * Shows an element in the element selection layer of one session.
 */
public interface ElementSelector {
    /**
     * Called every tick while the element is shown in the element selection layer.
     */
    void update(ElementSelectionContext context);
}
