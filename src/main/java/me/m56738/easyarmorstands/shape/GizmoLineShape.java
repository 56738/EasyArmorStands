package me.m56738.easyarmorstands.shape;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.shape.LineShape;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.gizmo.api.LineGizmo;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class GizmoLineShape extends GizmoShape implements LineShape {
    private final LineGizmo gizmo;
    private final Vector3dc defaultCenter;
    private final Quaterniondc defaultRotation;
    private final double defaultWidth;
    private final double defaultLength;
    private double offset;
    private Axis axis = Axis.Y;
    private ShapeColor color = ShapeColor.WHITE;

    public GizmoLineShape(LineGizmo gizmo) {
        super(gizmo);
        this.gizmo = gizmo;
        this.defaultCenter = new Vector3d(gizmo.getPosition());
        this.defaultRotation = new Quaterniond(gizmo.getRotation());
        this.defaultWidth = gizmo.getWidth();
        this.defaultLength = gizmo.getLength();
        reset();
    }

    @Override
    public void reset() {
        gizmo.setPosition(defaultCenter);
        gizmo.setRotation(defaultRotation);
        gizmo.setWidth(defaultWidth);
        gizmo.setLength(defaultLength);
        setAxis(Axis.Y);
        setColor(ShapeColor.WHITE);
        offset = 0;
    }

    @Override
    public Vector3dc getCenter() {
        return gizmo.getPosition();
    }

    @Override
    public GizmoLineShape setCenter(Vector3dc center) {
        gizmo.setPosition(center);
        return this;
    }

    @Override
    public Axis getAxis() {
        return axis;
    }

    @Override
    public GizmoLineShape setAxis(Axis axis) {
        this.axis = axis;
        gizmo.setAxis(GizmoAdapter.convert(axis));
        return this;
    }

    @Override
    public double getWidth() {
        return gizmo.getWidth();
    }

    @Override
    public GizmoLineShape setWidth(double width) {
        gizmo.setWidth(width);
        return this;
    }

    @Override
    public Quaterniondc getRotation() {
        return gizmo.getRotation();
    }

    @Override
    public GizmoLineShape setRotation(Quaterniondc rotation) {
        gizmo.setRotation(rotation);
        return this;
    }

    @Override
    public double getLength() {
        return gizmo.getLength();
    }

    @Override
    public GizmoLineShape setLength(double length) {
        gizmo.setLength(length);
        return this;
    }

    @Override
    public double getOffset() {
        return offset;
    }

    @Override
    public GizmoLineShape setOffset(double offset) {
        this.offset = offset;
        return this;
    }

    @Override
    public ShapeColor getColor() {
        return color;
    }

    @Override
    public GizmoLineShape setColor(ShapeColor color) {
        this.color = color;
        gizmo.setColor(GizmoAdapter.convert(color));
        return this;
    }

    @Override
    public void showGizmo() {
        updateOffset();
        super.showGizmo();
    }

    @Override
    public void updateGizmo() {
        updateOffset();
        super.updateGizmo();
    }

    private void updateOffset() {
        gizmo.setOffset(axis.getDirection().mul(offset - getLength() / 2, new Vector3d()).rotate(getRotation()));
    }
}
