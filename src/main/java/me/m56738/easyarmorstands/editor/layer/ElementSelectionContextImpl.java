package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.context.ElementSelectionContext;
import me.m56738.easyarmorstands.api.editor.context.InteractiveDrawContext;
import me.m56738.easyarmorstands.api.editor.context.ScopeKey;
import me.m56738.easyarmorstands.api.shape.BoundingBoxShape;
import me.m56738.easyarmorstands.api.shape.CircleShape;
import me.m56738.easyarmorstands.api.shape.LineShape;
import me.m56738.easyarmorstands.api.shape.PointShape;
import org.jspecify.annotations.NullMarked;

@NullMarked
record ElementSelectionContextImpl(
        InteractiveDrawContext context,
        boolean isGroupMode,
        ButtonHandler getGroupHandler
) implements ElementSelectionContext {
    @Override
    public void button(Button button, ButtonHandler handler) {
        context.button(button, handler);
    }

    @Override
    public LineShape line() {
        return context.line();
    }

    @Override
    public PointShape point() {
        return context.point();
    }

    @Override
    public CircleShape circle() {
        return context.circle();
    }

    @Override
    public BoundingBoxShape box() {
        return context.box();
    }

    @Override
    public void scope(ScopeKey key, Runnable action) {
        context.scope(key, action);
    }
}
