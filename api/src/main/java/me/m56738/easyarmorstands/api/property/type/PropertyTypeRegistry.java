package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.api.property.UnknownPropertyTypeException;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface PropertyTypeRegistry {
    /**
     * Registers the definition of a property type.
     * A property type must be registered before properties of that type can be added to an element.
     *
     * @throws IllegalArgumentException If a type with the same key is already registered.
     */
    <T> void register(PropertyType<T> type, PropertyTypeDefinition<T> definition);

    /**
     * Declares that values of a property type contain the value of another property type.
     * The child is automatically added to every element which has a property of the parent type.
     * <p>
     * Changes are always performed on the outermost property, but the history only contains the innermost
     * properties which were changed. The children don't have to cover the entire value of the parent. If something
     * else was changed as well, the history contains the entire outermost value instead.
     * <p>
     * The children of a property must not overlap.
     *
     * @param getter Extracts the value of the child from the value of the parent.
     * @param setter Returns a copy of the value of the parent with the value of the child replaced.
     *               Must not modify the original value.
     * @throws UnknownPropertyTypeException If one of the types is not registered.
     */
    <P, C> void registerChild(PropertyType<P> parent, PropertyType<C> child, Function<P, C> getter, BiFunction<P, C, P> setter);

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
