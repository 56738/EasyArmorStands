package me.m56738.easyarmorstands.shape;

import me.m56738.gizmo.api.GizmoFactory;

public class GizmoShapeProvider {
    private final GizmoFactory gizmoFactory;

    public GizmoShapeProvider(GizmoFactory gizmoFactory) {
        this.gizmoFactory = gizmoFactory;
    }

    public GizmoPointShape createPoint() {
        return new GizmoPointShape(gizmoFactory.createPoint());
    }

    public GizmoLineShape createLine() {
        return new GizmoLineShape(gizmoFactory.createLine());
    }

    public GizmoCircleShape createCircle() {
        return new GizmoCircleShape(gizmoFactory.createCircle());
    }

    public LineBoundingBoxShape createBox() {
        return new LineBoundingBoxShape(this::createLine);
    }
}
