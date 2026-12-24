package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.platform.api.entity.Player;

import java.util.Collection;

public interface PropertyContainerFactory {
    /**
     * Returns the properties of an element, with permission checks and history tracking.
     * <p>
     * Changes will be performed immediately (if allowed).
     * Call {@link PropertyContainer#commit()} to persist changes into the history.
     * <p>
     * Committing a property container will commit all pending changes of the player,
     * even those in other property containers.
     *
     * @param element the element whose properties should be returned
     * @param player  the player who is making the changes
     * @return a property container with permission checks and history tracking
     */
    PropertyContainer create(Element element, Player player);

    /**
     * Returns the properties of multiple elements, with permission checks and history tracking.
     * <p>
     * Changes will be performed immediately (if allowed).
     * Call {@link PropertyContainer#commit()} to persist changes into the history.
     * <p>
     * Reading a property will return the most common value.
     * Writing a property will attempt to change it in all elements which support it.
     * <p>
     * Committing a property container will commit all pending changes of the player,
     * even those in other property containers.
     *
     * @param elements the elements whose properties should be returned
     * @param player   the player who is making the changes
     * @return a property container with permission checks and history tracking
     */
    PropertyContainer create(Collection<Element> elements, Player player);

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
