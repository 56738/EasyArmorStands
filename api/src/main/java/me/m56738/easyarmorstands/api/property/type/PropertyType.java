package me.m56738.easyarmorstands.api.property.type;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.Keyed;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

/**
 * Identifies a property and the type of its value.
 * <p>
 * How values of a property type are named, formatted and guarded is described by its
 * {@link PropertyTypeDefinition}, registered in the {@link PropertyTypeRegistry}.
 *
 * @param <T> The value type.
 */
@NullMarked
@ApiStatus.NonExtendable
public interface PropertyType<T> extends Keyed {
    static <T> PropertyType<T> of(Key key) {
        return new PropertyTypeImpl<>(key);
    }
}
