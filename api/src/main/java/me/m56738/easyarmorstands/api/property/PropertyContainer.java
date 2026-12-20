package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public interface PropertyContainer {
    void forEach(@NotNull Consumer<@NotNull Property<?>> consumer);

    @Contract(pure = true)
    <T> @Nullable Property<T> getOrNull(@NotNull PropertyType<T> type);

    @Contract(pure = true)
    default <T> @NotNull Property<T> get(@NotNull PropertyType<T> type) {
        Property<T> property = getOrNull(type);
        if (property == null) {
            throw new UnknownPropertyException(type);
        }
        return property;
    }

    @Contract(pure = true)
    boolean isValid();

    void commit(@Nullable Component description);

    default void commit() {
        commit(null);
    }
}
