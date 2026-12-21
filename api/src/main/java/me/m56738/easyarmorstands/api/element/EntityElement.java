package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.platform.api.entity.Entity;

/**
 * An element which represents an entity.
 */
public interface EntityElement<E extends Entity> extends Element {
    /**
     * Returns the entity represented by this element.
     *
     * @return the entity
     */
    E getEntity();

    @Override
    EntityElementType<E> getType();

    @Override
    default EntityElementReference<E> getReference(ReferenceProvider provider) {
        return provider.createEntityElementReference(getType(), getEntity());
    }
}
