package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public interface PropertyContainer {
    /**
     * Visits all properties, except those which are children of another property.
     */
    void forEach(Consumer<Property<?>> consumer);

    /**
     * Returns the property of the given type, which may be a child of another property.
     */
    <T> @Nullable Property<T> getOrNull(PropertyType<T> type);

    default <T> Property<T> get(PropertyType<T> type) {
        Property<T> property = getOrNull(type);
        if (property == null) {
            throw new UnknownPropertyException(type);
        }
        return property;
    }
}
