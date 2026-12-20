package me.m56738.easyarmorstands.shape;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.shape.CircleShape;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.gizmo.api.CircleGizmo;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class GizmoCircleShape extends GizmoShape implements CircleShape {
    private final CircleGizmo gizmo;
    private final Vector3dc defaultCenter;
    private final Quaterniondc defaultRotation;
    private final double defaultWidth;
    private final double defaultRadius;
    private Axis axis = Axis.Y;
    private ShapeColor color = ShapeColor.WHITE;

    public GizmoCircleShape(CircleGizmo gizmo) {
        super(gizmo);
        this.gizmo = gizmo;
        this.defaultCenter = new Vector3d(gizmo.getPosition());
        this.defaultRotation = new Quaterniond(gizmo.getRotation());
        this.defaultWidth = gizmo.getWidth();
        this.defaultRadius = gizmo.getRadius();
        reset();
    }

    @Override
    public void reset() {
        gizmo.setPosition(defaultCenter);
        gizmo.setRotation(defaultRotation);
        gizmo.setWidth(defaultWidth);
        gizmo.setRadius(defaultRadius);
        setAxis(Axis.Y);
        setColor(ShapeColor.WHITE);
    }

    @Override
    public Vector3dc getCenter() {
        return gizmo.getPosition();
    }

    @Override
    public GizmoCircleShape setCenter(Vector3dc center) {
        gizmo.setPosition(center);
        return this;
    }

    @Override
    public Axis getAxis() {
        return axis;
    }

    @Override
    public GizmoCircleShape setAxis(Axis axis) {
        this.axis = axis;
        gizmo.setAxis(GizmoAdapter.convert(axis));
        return this;
    }

    @Override
    public double getWidth() {
        return gizmo.getWidth();
    }

    @Override
    public GizmoCircleShape setWidth(double width) {
        gizmo.setWidth(width);
        return this;
    }

    @Override
    public Quaterniondc getRotation() {
        return gizmo.getRotation();
    }

    @Override
    public GizmoCircleShape setRotation(Quaterniondc rotation) {
        gizmo.setRotation(rotation);
        return this;
    }

    @Override
    public double getRadius() {
        return gizmo.getRadius();
    }

    @Override
    public GizmoCircleShape setRadius(double radius) {
        gizmo.setRadius(radius);
        return this;
    }

    @Override
    public ShapeColor getColor() {
        return color;
    }

    @Override
    public GizmoCircleShape setColor(ShapeColor color) {
        this.color = color;
        gizmo.setColor(GizmoAdapter.convert(color));
        return this;
    }
}
