package me.m56738.easyarmorstands.session;

import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.world.PlatformWorld;
import me.m56738.easyarmorstands.util.EasMath;
import me.m56738.easyarmorstands.util.Util;
import me.m56738.gizmo.api.cursor.Cursor;
import me.m56738.gizmo.api.cursor.Intersection;
import org.jspecify.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class EyeRayImpl implements EyeRay {
    private final PlatformWorld world;
    private final Vector3dc origin;
    private final Vector3dc direction;
    private final Vector3dc target;
    private final double length;
    private final Cursor cursor;
    private final double threshold;
    private final float yaw;
    private final float pitch;
    private final Matrix4dc matrix;
    private @Nullable Matrix4dc inverseMatrix;

    public EyeRayImpl(PlatformWorld world, Location location, double length, double threshold) {
        this.world = world;
        this.origin = location.position();
        this.direction = EasMath.getDirection(location);
        this.target = origin.fma(length, direction, new Vector3d());
        this.length = length;
        this.cursor = Cursor.of(origin, target);
        this.threshold = threshold;
        this.yaw = location.yaw();
        this.pitch = location.pitch();
        this.matrix = Util.toMatrix4d(location);
    }

    private static @Nullable Vector3dc convert(@Nullable Intersection intersection) {
        if (intersection != null) {
            return intersection.positionOnTarget();
        } else {
            return null;
        }
    }

    @Override
    public PlatformWorld world() {
        return world;
    }

    @Override
    public Vector3dc origin() {
        return origin;
    }

    @Override
    public Vector3dc target() {
        return target;
    }

    @Override
    public Vector3dc point(double distance) {
        return origin.fma(distance, direction, new Vector3d());
    }

    @Override
    public double length() {
        return length;
    }

    @Override
    public double threshold() {
        return threshold;
    }

    @Override
    public float yaw() {
        return yaw;
    }

    @Override
    public float pitch() {
        return pitch;
    }

    @Override
    public Matrix4dc matrix() {
        return matrix;
    }

    @Override
    public Matrix4dc inverseMatrix() {
        Matrix4dc inverse = inverseMatrix;
        if (inverse == null) {
            inverse = matrix.invert(new Matrix4d());
            inverseMatrix = inverse;
        }
        return inverse;
    }

    @Override
    public @Nullable Vector3dc intersectPoint(Vector3dc position) {
        return intersectPoint(position, 1);
    }

    @Override
    public @Nullable Vector3dc intersectPoint(Vector3dc position, double scale) {
        return convert(cursor.intersectPoint(position, threshold() * scale));
    }

    @Override
    public @Nullable Vector3dc intersectLine(Vector3dc start, Vector3dc end) {
        return intersectLine(start, end, 1);
    }

    @Override
    public @Nullable Vector3dc intersectLine(Vector3dc start, Vector3dc end, double scale) {
        return convert(cursor.intersectLine(start, end, threshold * scale));
    }

    @Override
    public @Nullable Vector3dc intersectPlane(Vector3dc point, Vector3dc normal) {
        return convert(cursor.intersectPlane(point, normal));
    }

    @Override
    public @Nullable Vector3dc intersectPlane(Vector3dc point, Vector3dc normal, double range) {
        return convert(cursor.intersectPlane(point, normal, range));
    }

    @Override
    public @Nullable Vector3dc intersectCircle(Vector3dc point, Vector3dc normal, double radius) {
        return intersectCircle(point, normal, radius, 1);
    }

    @Override
    public @Nullable Vector3dc intersectCircle(Vector3dc point, Vector3dc normal, double radius, double scale) {
        return convert(cursor.intersectCircle(point, normal, radius, threshold * scale));
    }

    @Override
    public @Nullable Vector3dc intersectBox(BoundingBox box) {
        return convert(cursor.intersectBox(box.getMinPosition(), box.getMaxPosition()));
    }
}
