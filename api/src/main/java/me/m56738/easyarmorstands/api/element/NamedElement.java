package me.m56738.easyarmorstands.api.element;

import net.kyori.adventure.text.Component;

/**
 * An element which has a name.
 */
public interface NamedElement extends Element {
    /**
     * Returns the name of the element.
     *
     * @return the name
     */
    Component getName();
}
