package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * The properties of an element.
 *
 * @see PropertyContainerFactory#createRegistry(me.m56738.easyarmorstands.api.element.Element)
 */
@NullMarked
@ApiStatus.NonExtendable
public interface PropertyRegistry extends PropertyContainer {
    /**
     * Adds a property, replacing any previous property of the same type.
     *
     * @throws UnknownPropertyTypeException If no definition was registered for the type.
     * @see me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry#register
     */
    <T> void register(PropertyType<T> type, ValueAccessor<T> accessor);
}
