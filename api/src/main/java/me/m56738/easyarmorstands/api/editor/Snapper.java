package me.m56738.easyarmorstands.api.editor;

import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector3d;

@ApiStatus.NonExtendable
public interface Snapper {
    double snapOffset(double offset);

    default void snapOffset(Vector3d offset) {
        offset.x = snapOffset(offset.x);
        offset.y = snapOffset(offset.y);
        offset.z = snapOffset(offset.z);
    }

    double snapPosition(double position);

    default void snapPosition(Vector3d position) {
        position.x = snapPosition(position.x);
        position.y = snapPosition(position.y);
        position.z = snapPosition(position.z);
    }

    double snapAngle(double angle);
}
