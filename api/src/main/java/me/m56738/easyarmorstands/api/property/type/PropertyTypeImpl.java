package me.m56738.easyarmorstands.api.property.type;

import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

import java.util.Objects;

@NullMarked
record PropertyTypeImpl<T>(Key key) implements PropertyType<T> {
    PropertyTypeImpl {
        Objects.requireNonNull(key);
    }
}
