package me.m56738.easyarmorstands.api.element;

import org.jspecify.annotations.Nullable;

/**
 * Stable reference which can find an element even after it was deleted and recreated or
 * after the chunk was unloaded and loaded.
 *
 * @see EntityElementReference
 */
public interface ElementReference {
    /**
     * Returns the type of the element.
     *
     * @return the type
     */
    ElementType getType();

    /**
     * Attempts to find the element.
     * <p>
     * Usually creates a new element instance representing the same element.
     *
     * @return the element or {@code null}
     */
    @Nullable Element getElement();
}
