package me.m56738.easyarmorstands.platform.reference;

import java.util.function.Function;
import java.util.function.Supplier;

public interface Reference<T> extends Supplier<T> {
    boolean isValid();

    default <R> Reference<R> map(Function<T, R> mapper) {
        return new MappedReference<>(this, mapper);
    }
}
