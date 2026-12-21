package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.property.PropertyRegistry;
import me.m56738.easyarmorstands.platform.api.entity.Entity;

/**
 * An element which allows registering properties into it.
 */
public interface ConfigurableEntityElement<E extends Entity> extends EntityElement<E> {
    @Override
    PropertyRegistry getProperties();
}
