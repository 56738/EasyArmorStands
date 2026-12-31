package me.m56738.easyarmorstands.shape;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.shape.BoundingBoxShape;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.gizmo.api.GizmoInterpolation;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.function.Supplier;

public class LineBoundingBoxShape implements BoundingBoxShape, EditorShape {
    private static final BoundingBox DEFAULT_BOX = BoundingBox.of(new Vector3d());
    private final Line[] lines;
    private final double defaultLineWidth;
    private BoundingBox box = DEFAULT_BOX;
    private double lineWidth;
    private ShapeColor color = ShapeColor.WHITE;

    public LineBoundingBoxShape(Supplier<GizmoLineShape> lineSupplier) {
        this.lines = new Line[]{
                new Line(lineSupplier.get(), Axis.X, new Vector3d(0.5, 0, 0)),
                new Line(lineSupplier.get(), Axis.X, new Vector3d(0.5, 0, 1)),
                new Line(lineSupplier.get(), Axis.X, new Vector3d(0.5, 1, 0)),
                new Line(lineSupplier.get(), Axis.X, new Vector3d(0.5, 1, 1)),
                new Line(lineSupplier.get(), Axis.Y, new Vector3d(0, 0.5, 0)),
                new Line(lineSupplier.get(), Axis.Y, new Vector3d(0, 0.5, 1)),
                new Line(lineSupplier.get(), Axis.Y, new Vector3d(1, 0.5, 0)),
                new Line(lineSupplier.get(), Axis.Y, new Vector3d(1, 0.5, 1)),
                new Line(lineSupplier.get(), Axis.Z, new Vector3d(0, 0, 0.5)),
                new Line(lineSupplier.get(), Axis.Z, new Vector3d(1, 0, 0.5)),
                new Line(lineSupplier.get(), Axis.Z, new Vector3d(0, 1, 0.5)),
                new Line(lineSupplier.get(), Axis.Z, new Vector3d(1, 1, 0.5))
        };
        this.defaultLineWidth = lines[0].shape.getWidth();
        reset();
    }

    @Override
    public void reset() {
        box = DEFAULT_BOX;
        lineWidth = defaultLineWidth;
        color = ShapeColor.WHITE;
    }

    @Override
    public void setInterpolation(GizmoInterpolation interpolation) {
        for (Line line : lines) {
            line.shape.setInterpolation(interpolation);
        }
    }

    @Override
    public BoundingBox getBoundingBox() {
        return box;
    }

    @Override
    public LineBoundingBoxShape setBoundingBox(BoundingBox box) {
        this.box = BoundingBox.of(box);
        return this;
    }

    @Override
    public double getLineWidth() {
        return lineWidth;
    }

    @Override
    public LineBoundingBoxShape setLineWidth(double lineWidth) {
        this.lineWidth = lineWidth;
        return this;
    }

    @Override
    public ShapeColor getColor() {
        return color;
    }

    @Override
    public LineBoundingBoxShape setColor(ShapeColor color) {
        this.color = color;
        return this;
    }

    private void refresh() {
        for (Line line : lines) {
            line.refresh(box, lineWidth, color);
        }
    }

    @Override
    public void showGizmo() {
        refresh();
        for (Line line : lines) {
            line.shape.showGizmo();
        }
    }

    @Override
    public void updateGizmo() {
        refresh();
        for (Line line : lines) {
            line.shape.updateGizmo();
        }
    }

    @Override
    public void hideGizmo() {
        for (Line line : lines) {
            line.shape.hideGizmo();
        }
    }

    private static class Line {
        private final GizmoLineShape shape;
        private final Axis axis;
        private final Vector3dc offset;
        private final Vector3d position = new Vector3d();
        private final Vector3d size = new Vector3d();

        private Line(GizmoLineShape shape, Axis axis, Vector3dc offset) {
            this.shape = shape;
            this.axis = axis;
            this.offset = offset;
            shape.setAxis(axis);
        }

        private void refresh(BoundingBox box, double width, ShapeColor color) {
            Vector3dc min = box.getMinPosition();
            Vector3dc max = box.getMaxPosition();
            max.sub(min, size);
            min.fma(offset, size, position);
            shape.setCenter(position)
                    .setWidth(width)
                    .setLength(axis.getDirection().dot(size) + width)
                    .setColor(color);
        }
    }
}
