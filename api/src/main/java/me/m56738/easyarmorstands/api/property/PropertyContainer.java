package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public interface PropertyContainer {
    void forEach(Consumer<Property<?>> consumer);

    <T> @Nullable Property<T> getOrNull(PropertyType<T> type);

    default <T> Property<T> get(PropertyType<T> type) {
        Property<T> property = getOrNull(type);
        if (property == null) {
            throw new UnknownPropertyException(type);
        }
        return property;
    }

    boolean isValid();

    void commit(@Nullable Component description);

    default void commit() {
        commit(null);
    }
}
