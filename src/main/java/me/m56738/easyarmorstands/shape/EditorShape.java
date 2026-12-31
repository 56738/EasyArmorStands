package me.m56738.easyarmorstands.shape;

import me.m56738.gizmo.api.GizmoInterpolation;

public interface EditorShape {
    void reset();

    void setInterpolation(GizmoInterpolation interpolation);

    void showGizmo();

    void updateGizmo();

    void hideGizmo();
}
