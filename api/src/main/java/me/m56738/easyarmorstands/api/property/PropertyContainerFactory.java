package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;

import java.util.Collection;

public interface PropertyContainerFactory {
    /**
     * Returns the properties of multiple elements.
     * <p>
     * Reading a property will return the most common value.
     * Changing it in a {@link Transaction} will change it in all elements which support it, or fail without changing any.
     */
    PropertyContainer create(Collection<Element> elements);

    /**
     * Creates the property registry of an element.
     * The element should hold on to it and return it from {@link Element#getProperties()}.
     */
    PropertyRegistry createRegistry(Element element);

    /**
     * Creates an empty property map, for example to {@link ElementType#spawn(PropertyContainer) spawn} an element.
     */
    PropertyMap createMap();
}
