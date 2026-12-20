package me.m56738.easyarmorstands.api.shape;

import me.m56738.easyarmorstands.api.Axis;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

@ApiStatus.NonExtendable
public interface LineShape {
    /**
     * Sets the center, rotation, offset and length to connect two points with this line.
     *
     * @param from The first point of the line.
     * @param to   The second point of the line.
     */
    default LineShape setFromTo(Vector3dc from, Vector3dc to) {
        Vector3dc delta = to.sub(from, new Vector3d());
        if (delta.lengthSquared() < 1e-4) {
            return setCenter(from)
                    .setRotation(new Quaterniond())
                    .setLength(0)
                    .setOffset(0);
        }
        double length = delta.length();
        return setCenter(from)
                .setRotation(new Quaterniond().rotationTo(getAxis().getDirection(), delta))
                .setLength(length)
                .setOffset(length / 2);
    }

    Vector3dc getCenter();

    LineShape setCenter(Vector3dc center);

    Axis getAxis();

    LineShape setAxis(Axis axis);

    double getWidth();

    LineShape setWidth(double width);

    Quaterniondc getRotation();

    LineShape setRotation(Quaterniondc rotation);

    double getLength();

    LineShape setLength(double length);

    double getOffset();

    LineShape setOffset(double offset);

    ShapeColor getColor();

    LineShape setColor(ShapeColor color);
}
