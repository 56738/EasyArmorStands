package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * An element which can be selected in the editor.
 */
public interface SelectableElement extends EditableElement, NamedElement {
    /**
     * Creates the selector which shows the element in the element selection layer of the session.
     *
     * @param session the session
     * @return a selector
     * @see Session#createElementSelector(SelectableElement, me.m56738.easyarmorstands.api.editor.button.Button)
     */
    @Contract(pure = true)
    @NotNull ElementSelector createSelector(@NotNull Session session);

    /**
     * Creates a layer which allows editing the element.
     *
     * @param session the session
     * @return a layer
     */
    @Contract(pure = true)
    @NotNull Layer createLayer(@NotNull Session session);
}
