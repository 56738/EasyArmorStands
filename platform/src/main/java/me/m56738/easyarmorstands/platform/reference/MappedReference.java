package me.m56738.easyarmorstands.platform.reference;

import java.util.function.Function;

record MappedReference<T, R>(Reference<T> source, Function<T, R> mapper) implements Reference<R> {
    @Override
    public boolean isValid() {
        return source.isValid();
    }

    @Override
    public R get() {
        return mapper.apply(source.get());
    }
}
