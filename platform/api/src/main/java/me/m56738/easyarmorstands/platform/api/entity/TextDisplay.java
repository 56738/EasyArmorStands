package me.m56738.easyarmorstands.platform.api.entity;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface TextDisplay extends Display {
    enum TextAlignment {
        CENTER,
        LEFT,
        RIGHT,
    }
}
