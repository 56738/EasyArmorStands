package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.api.formatter.ValueFormatter;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Describes how values of a {@link PropertyType} are named, formatted and guarded.
 *
 * @param <T> The value type.
 */
@NullMarked
@ApiStatus.NonExtendable
public interface PropertyTypeDefinition<T> {
    static <T> Builder<T> builder() {
        return new PropertyTypeDefinitionImpl.Builder<>();
    }

    Component getName();

    ValueFormatter<T> getFormatter();

    /**
     * The permission required to change values of this property type, or null if none is required.
     */
    @Nullable String getPermission();

    boolean isCopyable();

    /**
     * Whether only players in creative mode may copy values of this property type.
     * Used for values which would otherwise allow players to duplicate items.
     */
    boolean isCopyCreativeOnly();

    interface Builder<T> {
        Builder<T> name(Component name);

        Builder<T> formatter(ValueFormatter<T> formatter);

        Builder<T> permission(String permission);

        Builder<T> copyable(boolean copyable);

        Builder<T> copyCreativeOnly(boolean copyCreativeOnly);

        /**
         * @throws NullPointerException If the name or formatter is missing.
         */
        PropertyTypeDefinition<T> build();
    }
}
