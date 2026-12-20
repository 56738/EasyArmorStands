package me.m56738.easyarmorstands.platform.api.entity;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface Display extends Entity {
    enum Billboard {
        FIXED,
        VERTICAL,
        HORIZONTAL,
        CENTER,
    }

    record Brightness(int blockLight, int skyLight) {
    }
}
