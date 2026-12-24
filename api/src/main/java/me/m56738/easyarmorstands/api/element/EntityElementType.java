package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.api.entity.EntityType;
import org.jspecify.annotations.Nullable;

public interface EntityElementType<E extends Entity> extends ElementType {
    EntityType getEntityType();

    Class<E> getEntityClass();

    @Nullable EntityElement<E> getElement(E entity);

    @Override
    EntityElement<E> spawn(ElementSpawnContext context) throws ChangeException;
}
