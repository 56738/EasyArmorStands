package me.m56738.easyarmorstands.session.context;

import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.shape.InterpolationResolver;
import me.m56738.easyarmorstands.shape.ShapeManager;
import me.m56738.gizmo.api.GizmoInterpolation;

public class ButtonDrawContextImpl extends DrawContextImpl implements ButtonDrawContext {
    private final boolean focused;
    private final boolean selected;

    ButtonDrawContextImpl(ShapeManager shapes, InterpolationResolver interpolationResolver, Object scope, GizmoInterpolation interpolation, boolean focused, boolean selected) {
        super(shapes, interpolationResolver, scope, interpolation);
        this.focused = focused;
        this.selected = selected;
    }

    @Override
    public boolean isFocused() {
        return focused;
    }

    @Override
    public boolean isSelected() {
        return selected;
    }
}
