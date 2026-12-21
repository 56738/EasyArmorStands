package me.m56738.easyarmorstands.api.util;

import org.joml.Quaterniondc;

public interface RotationProvider {
    static RotationProvider of(Quaterniondc rotation) {
        if (rotation.equals(identity().getRotation())) {
            return identity();
        }
        return new RotationProviderImpl(rotation);
    }

    static RotationProvider identity() {
        return RotationProviderImpl.IDENTITY;
    }

    Quaterniondc getRotation();
}
