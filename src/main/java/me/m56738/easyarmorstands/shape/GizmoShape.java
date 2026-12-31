package me.m56738.easyarmorstands.shape;

import me.m56738.gizmo.api.Gizmo;
import me.m56738.gizmo.api.GizmoInterpolation;

public abstract class GizmoShape implements EditorShape {
    private final Gizmo gizmo;

    protected GizmoShape(Gizmo gizmo) {
        this.gizmo = gizmo;
    }

    @Override
    public void setInterpolation(GizmoInterpolation interpolation) {
        gizmo.setInterpolation(interpolation);
    }

    @Override
    public void showGizmo() {
        gizmo.show();
    }

    @Override
    public void updateGizmo() {
        gizmo.update();
    }

    @Override
    public void hideGizmo() {
        gizmo.hide();
    }
}
