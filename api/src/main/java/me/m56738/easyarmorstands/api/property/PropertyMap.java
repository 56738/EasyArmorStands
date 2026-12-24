package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import org.jetbrains.annotations.ApiStatus;

/**
 * A mutable collection of property values which are not attached to an element.
 */
@ApiStatus.NonExtendable
public interface PropertyMap extends PropertyContainer {
    /**
     * @throws UnknownPropertyTypeException If no definition was registered for the type.
     */
    <T> void put(PropertyType<T> type, T value);

    void putAll(PropertyContainer container);

    void remove(PropertyType<?> type);

    boolean isEmpty();

    void clear();
}
