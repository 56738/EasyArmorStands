package me.m56738.easyarmorstands.platform.reference;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@NullMarked
public final class Holder<T> implements Reference<T> {
    private @Nullable T value;

    @Override
    public boolean isValid() {
        return value != null;
    }

    @Override
    public T get() {
        T v = value;
        if (v == null) {
            throw new IllegalStateException();
        }
        return v;
    }

    public void set(T value) {
        this.value = Objects.requireNonNull(value);
    }

    public void clear() {
        this.value = null;
    }
}
