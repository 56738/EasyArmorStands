package me.m56738.easyarmorstands.api.editor;

import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.api.world.World;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;
import org.joml.Intersectiond;
import org.joml.Matrix4dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

@ApiStatus.NonExtendable
public interface EyeRay {
    World world();

    Vector3dc origin();

    Vector3dc target();

    default Vector3dc point(double distance) {
        Vector3dc origin = origin();
        return target().sub(origin, new Vector3d())
                .normalize(distance)
                .add(origin);
    }

    double length();

    double threshold();

    float yaw();

    float pitch();

    Matrix4dc matrix();

    Matrix4dc inverseMatrix();

    default boolean isInRange(Location location) {
        return world().equals(location.world()) && isInRange(location.position());
    }

    default boolean isInRange(Vector3dc position) {
        return isInRange(position.x(), position.y(), position.z());
    }

    default boolean isInRange(double x, double y, double z) {
        double range = length();
        return origin().distanceSquared(x, y, z) <= range * range;
    }

    default Vector3dc projectPoint(Vector3dc position) {
        Vector3dc origin = origin();
        Vector3dc target = target();
        return Intersectiond.findClosestPointOnLineSegment(
                origin.x(), origin.y(), origin.z(),
                target.x(), target.y(), target.z(),
                position.x(), position.y(), position.z(),
                new Vector3d());
    }

    @Nullable Vector3dc intersectPoint(Vector3dc position);

    @Nullable Vector3dc intersectPoint(Vector3dc position, double scale);

    @Nullable Vector3dc intersectLine(Vector3dc start, Vector3dc end);

    @Nullable Vector3dc intersectLine(Vector3dc start, Vector3dc end, double scale);

    @Nullable Vector3dc intersectPlane(Vector3dc point, Vector3dc normal);

    @Nullable Vector3dc intersectPlane(Vector3dc point, Vector3dc normal, double range);

    @Nullable Vector3dc intersectCircle(Vector3dc point, Vector3dc normal, double radius);

    @Nullable Vector3dc intersectCircle(Vector3dc point, Vector3dc normal, double radius, double scale);

    @Nullable Vector3dc intersectBox(BoundingBox box);
}
