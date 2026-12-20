package me.m56738.easyarmorstands.platform.api.entity;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ArmorStand extends Entity {
    enum LockType {
        ADDING_OR_CHANGING,
        REMOVING_OR_CHANGING,
        ADDING,
    }
}
