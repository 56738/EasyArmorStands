package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.api.property.UnknownPropertyTypeException;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

public interface PropertyTypeRegistry {
    /**
     * Registers the definition of a property type.
     * A property type must be registered before properties of that type can be added to an element.
     *
     * @throws IllegalArgumentException If a type with the same key is already registered.
     */
    <T> void register(PropertyType<T> type, PropertyTypeDefinition<T> definition);

    void unregister(PropertyType<?> type);

    @Nullable PropertyType<?> getTypeOrNull(Key key);

    default PropertyType<?> getType(Key key) {
        PropertyType<?> type = getTypeOrNull(key);
        if (type == null) {
            throw new UnknownPropertyTypeException(key);
        }
        return type;
    }

    <T> @Nullable PropertyTypeDefinition<T> getDefinitionOrNull(PropertyType<T> type);

    default <T> PropertyTypeDefinition<T> getDefinition(PropertyType<T> type) {
        PropertyTypeDefinition<T> definition = getDefinitionOrNull(type);
        if (definition == null) {
            throw new UnknownPropertyTypeException(type.key());
        }
        return definition;
    }
}
