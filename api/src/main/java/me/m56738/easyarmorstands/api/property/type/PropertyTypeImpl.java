package me.m56738.easyarmorstands.api.property.type;

import net.kyori.adventure.key.Key;

import java.util.Objects;

record PropertyTypeImpl<T>(Key key) implements PropertyType<T> {
    PropertyTypeImpl {
        Objects.requireNonNull(key);
    }
}
