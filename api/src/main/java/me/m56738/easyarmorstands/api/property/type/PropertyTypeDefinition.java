package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.api.formatter.ValueFormatter;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Predicate;

/**
 * Describes how values of a {@link PropertyType} are named, formatted and guarded.
 *
 * @param <T> The value type.
 */
@ApiStatus.NonExtendable
public interface PropertyTypeDefinition<T> {
    static <T> Builder<T> builder() {
        return new PropertyTypeDefinitionImpl.Builder<>();
    }

    Component getName();

    ValueFormatter<T> getFormatter();

    /**
     * Whether the player is allowed to change values of this property type.
     */
    boolean canChange(Player player);

    boolean isCopyable();

    /**
     * Whether only players in creative mode may copy values of this property type.
     * Used for values which would otherwise allow players to duplicate items.
     */
    boolean isCopyCreativeOnly();

    interface Builder<T> {
        Builder<T> name(Component name);

        Builder<T> formatter(ValueFormatter<T> formatter);

        /**
         * Restricts who can change values of this property type. By default, every player can.
         */
        Builder<T> canChange(Predicate<Player> predicate);

        Builder<T> copyable(boolean copyable);

        Builder<T> copyCreativeOnly(boolean copyCreativeOnly);

        /**
         * @throws NullPointerException If the name or formatter is missing.
         */
        PropertyTypeDefinition<T> build();
    }
}
