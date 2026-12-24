package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.transaction.ChangeException;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Reads and writes the value behind a property.
 *
 * @param <T> The value type.
 * @see PropertyRegistry#register(me.m56738.easyarmorstands.api.property.type.PropertyType, ValueAccessor)
 */
public interface ValueAccessor<T> {
    static <T> ValueAccessor<T> of(Supplier<T> getter, Consumer<T> setter) {
        return new ValueAccessor<>() {
            @Override
            public T getValue() {
                return getter.get();
            }

            @Override
            public void setValue(T value) {
                setter.accept(value);
            }
        };
    }

    /**
     * Adapts a getter and setter which use null for absent values.
     */
    static <T> ValueAccessor<Optional<T>> ofNullable(Supplier<@Nullable T> getter, Consumer<@Nullable T> setter) {
        return new ValueAccessor<>() {
            @Override
            public Optional<T> getValue() {
                return Optional.ofNullable(getter.get());
            }

            @Override
            public void setValue(Optional<T> value) {
                setter.accept(value.orElse(null));
            }
        };
    }

    /**
     * Returns the current value. The returned object must not be affected by later changes, return a copy if necessary.
     */
    T getValue();

    /**
     * @throws ChangeException If the value could not be changed. The previous value must still be in effect.
     */
    void setValue(T value) throws ChangeException;
}
