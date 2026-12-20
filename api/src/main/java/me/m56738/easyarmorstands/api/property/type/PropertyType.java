package me.m56738.easyarmorstands.api.property.type;

import me.m56738.easyarmorstands.api.formatter.ValueFormatter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.Keyed;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface PropertyType<T> extends Keyed {
    static <T> Builder<T> builder(Key key) {
        return new PropertyTypeImpl.Builder<>(key);
    }

    static <T> Builder<T> builder(Key key, Class<T> type) {
        return PropertyType.builder(key);
    }

    @Nullable String getPermission();

    boolean isCopyable();

    /**
     * Whether only players in creative mode may copy values of this property.
     * Used for values which would otherwise allow players to duplicate items.
     */
    boolean isCopyCreativeOnly();

    /**
     * Display name of this property.
     *
     * @return Display name.
     */
    @NotNull Component getName();

    /**
     * The formatter for values of this property.
     * If absent, values are formatted by EasyArmorStands, see {@link PropertyFormatter}.
     *
     * @return The formatter.
     */
    @Nullable ValueFormatter<T> getFormatter();

    default @NotNull T cloneValue(@NotNull T value) {
        return value;
    }

    interface Builder<T> {
        Builder<T> name(Component name);

        Builder<T> formatter(ValueFormatter<T> formatter);

        Builder<T> permission(String permission);

        Builder<T> copyable(boolean copyable);

        Builder<T> copyCreativeOnly(boolean copyCreativeOnly);

        PropertyType<T> build();
    }
}
