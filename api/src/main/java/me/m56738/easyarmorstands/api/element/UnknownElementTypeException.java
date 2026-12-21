package me.m56738.easyarmorstands.api.element;

import net.kyori.adventure.key.Key;

public class UnknownElementTypeException extends RuntimeException {
    private final Key key;

    public UnknownElementTypeException(Key key) {
        super(key.asString());
        this.key = key;
    }

    public Key getKey() {
        return key;
    }
}
