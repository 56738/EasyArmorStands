package me.m56738.easyarmorstands.shape;

import me.m56738.easyarmorstands.api.shape.PointShape;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.gizmo.api.PointGizmo;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class GizmoPointShape extends GizmoShape implements PointShape {
    private final PointGizmo gizmo;
    private final Vector3dc defaultPosition;
    private final Quaterniondc defaultRotation;
    private final double defaultSize;
    private ShapeColor color = ShapeColor.WHITE;

    public GizmoPointShape(PointGizmo gizmo) {
        super(gizmo);
        this.gizmo = gizmo;
        this.defaultPosition = new Vector3d(gizmo.getPosition());
        this.defaultRotation = new Quaterniond(gizmo.getRotation());
        this.defaultSize = gizmo.getSize();
        reset();
    }

    @Override
    public void reset() {
        gizmo.setPosition(defaultPosition);
        gizmo.setRotation(defaultRotation);
        gizmo.setSize(defaultSize);
        gizmo.setBillboard(true);
        setColor(ShapeColor.WHITE);
    }

    @Override
    public double getSize() {
        return gizmo.getSize();
    }

    @Override
    public GizmoPointShape setSize(double size) {
        gizmo.setSize(size);
        return this;
    }

    @Override
    public Vector3dc getPosition() {
        return gizmo.getPosition();
    }

    @Override
    public GizmoPointShape setPosition(Vector3dc position) {
        gizmo.setPosition(position);
        return this;
    }

    @Override
    public Quaterniondc getRotation() {
        return gizmo.getRotation();
    }

    @Override
    public GizmoPointShape setRotation(Quaterniondc rotation) {
        gizmo.setRotation(rotation);
        return this;
    }

    @Override
    public boolean isBillboard() {
        return gizmo.isBillboard();
    }

    @Override
    public GizmoPointShape setBillboard(boolean billboard) {
        gizmo.setBillboard(billboard);
        return this;
    }

    @Override
    public ShapeColor getColor() {
        return color;
    }

    @Override
    public GizmoPointShape setColor(ShapeColor color) {
        this.color = color;
        gizmo.setColor(GizmoAdapter.convert(color));
        return this;
    }
}
