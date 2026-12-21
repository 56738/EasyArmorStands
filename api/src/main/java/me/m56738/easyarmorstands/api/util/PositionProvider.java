package me.m56738.easyarmorstands.api.util;

import org.joml.Vector3dc;

public interface PositionProvider {
    static PositionProvider of(Vector3dc position) {
        return new PositionProviderImpl(position);
    }

    Vector3dc getPosition();
}
