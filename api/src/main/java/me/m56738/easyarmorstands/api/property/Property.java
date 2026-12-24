package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.api.transaction.Transaction;
import org.jetbrains.annotations.ApiStatus;

/**
 * A property of an element. Use a {@link Transaction} to change its value.
 *
 * @param <T> The value type.
 */
@ApiStatus.NonExtendable
public interface Property<T> {
    /**
     * Returns the type of this property.
     *
     * @return The type.
     */
    PropertyType<T> getType();

    /**
     * Returns the definition which was registered for the type of this property.
     */
    PropertyTypeDefinition<T> getDefinition();

    /**
     * Returns the current value of this property.
     *
     * @return The current value.
     */
    T getValue();
}
