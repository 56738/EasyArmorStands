package me.m56738.easyarmorstands.api.shape;

import me.m56738.easyarmorstands.api.Axis;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;

@ApiStatus.NonExtendable
public interface CircleShape {
    Vector3dc getCenter();

    CircleShape setCenter(Vector3dc center);

    Axis getAxis();

    CircleShape setAxis(Axis axis);

    double getWidth();

    CircleShape setWidth(double width);

    Quaterniondc getRotation();

    CircleShape setRotation(Quaterniondc rotation);

    double getRadius();

    CircleShape setRadius(double radius);

    ShapeColor getColor();

    CircleShape setColor(ShapeColor color);
}
