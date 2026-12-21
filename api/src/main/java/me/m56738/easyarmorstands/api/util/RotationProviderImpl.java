package me.m56738.easyarmorstands.api.util;

import org.joml.Quaterniond;
import org.joml.Quaterniondc;

class RotationProviderImpl implements RotationProvider {
    static final RotationProviderImpl IDENTITY = new RotationProviderImpl(new Quaterniond());

    private final Quaterniondc rotation;

    RotationProviderImpl(Quaterniondc rotation) {
        this.rotation = new Quaterniond(rotation);
    }

    @Override
    public Quaterniondc getRotation() {
        return rotation;
    }
}
