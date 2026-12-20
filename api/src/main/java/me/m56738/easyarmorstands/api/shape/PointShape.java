package me.m56738.easyarmorstands.api.shape;

import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;

@ApiStatus.NonExtendable
public interface PointShape {
    double getSize();

    PointShape setSize(double size);

    Vector3dc getPosition();

    PointShape setPosition(Vector3dc position);

    Quaterniondc getRotation();

    PointShape setRotation(Quaterniondc rotation);

    boolean isBillboard();

    PointShape setBillboard(boolean billboard);

    ShapeColor getColor();

    PointShape setColor(ShapeColor color);
}
