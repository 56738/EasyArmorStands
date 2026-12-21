package me.m56738.easyarmorstands.api.property;

import net.kyori.adventure.key.Key;

public class UnknownPropertyTypeException extends RuntimeException {
    private final Key key;

    public UnknownPropertyTypeException(Key key) {
        super(key.asString());
        this.key = key;
    }

    public Key getKey() {
        return key;
    }
}
