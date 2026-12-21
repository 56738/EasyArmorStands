package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.entity.EntityType;
import org.jspecify.annotations.Nullable;

public interface EntityElementType<E extends Entity> extends ElementType {
    EntityType getEntityType();

    Class<E> getEntityClass();

    @Nullable EntityElement<E> getElement(E entity);

    @Override
    EntityElement<E> spawn(PropertyContainer properties) throws ElementSpawnException;
}
