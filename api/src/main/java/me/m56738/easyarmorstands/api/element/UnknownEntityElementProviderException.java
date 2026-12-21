package me.m56738.easyarmorstands.api.element;

import net.kyori.adventure.key.Key;

public class UnknownEntityElementProviderException extends RuntimeException {
    private final Key key;

    public UnknownEntityElementProviderException(Key key) {
        super(key.asString());
        this.key = key;
    }

    public Key getKey() {
        return key;
    }
}
