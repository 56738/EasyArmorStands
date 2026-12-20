package me.m56738.easyarmorstands.platform.api.entity;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ItemDisplay extends Display {
    enum ItemDisplayTransform {
        NONE,
        THIRDPERSON_LEFTHAND,
        THIRDPERSON_RIGHTHAND,
        FIRSTPERSON_LEFTHAND,
        FIRSTPERSON_RIGHTHAND,
        HEAD,
        GUI,
        GROUND,
        FIXED,
    }
}
