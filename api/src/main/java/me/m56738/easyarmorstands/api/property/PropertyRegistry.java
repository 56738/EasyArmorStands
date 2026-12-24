package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import org.jetbrains.annotations.ApiStatus;

/**
 * The properties of an element.
 *
 * @see PropertyContainerFactory#createRegistry(me.m56738.easyarmorstands.api.element.Element)
 */
@ApiStatus.NonExtendable
public interface PropertyRegistry extends PropertyContainer {
    /**
     * Adds a property and its children, replacing any previous property of the same type.
     *
     * @throws UnknownPropertyTypeException If no definition was registered for the type or one of its children.
     * @throws IllegalArgumentException     If the type or one of its children is already part of a different property.
     * @see me.m56738.easyarmorstands.api.property.type.PropertyTypeRegistry#register
     */
    <T> void register(PropertyType<T> type, ValueAccessor<T> accessor);
}
