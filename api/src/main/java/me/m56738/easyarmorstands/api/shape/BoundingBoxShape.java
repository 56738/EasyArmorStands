package me.m56738.easyarmorstands.api.shape;

import me.m56738.easyarmorstands.api.util.BoundingBox;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface BoundingBoxShape {
    BoundingBox getBoundingBox();

    BoundingBoxShape setBoundingBox(BoundingBox box);

    double getLineWidth();

    BoundingBoxShape setLineWidth(double lineWidth);

    ShapeColor getColor();

    BoundingBoxShape setColor(ShapeColor color);
}
