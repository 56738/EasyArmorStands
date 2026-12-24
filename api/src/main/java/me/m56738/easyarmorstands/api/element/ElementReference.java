package me.m56738.easyarmorstands.api.element;

import org.jspecify.annotations.Nullable;

/**
 * Stable reference which can find an element even after it was deleted and recreated or
 * after the chunk was unloaded and loaded.
 * <p>
 * References are immutable and must implement {@link Object#equals} and {@link Object#hashCode}: Two references are equal
 * if they refer to the same element, even if it was moved or changed in between.
 *
 * @see EntityElementReference
 */
public interface ElementReference {
    /**
     * Attempts to find the element.
     * <p>
     * Usually creates a new element instance representing the same element.
     *
     * @return the element or {@code null}
     */
    @Nullable Element getElement();
}
