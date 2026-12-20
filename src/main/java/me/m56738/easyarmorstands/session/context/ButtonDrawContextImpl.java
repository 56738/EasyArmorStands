package me.m56738.easyarmorstands.session.context;

import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.shape.ShapeManager;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ButtonDrawContextImpl extends DrawContextImpl implements ButtonDrawContext {
    private final boolean focused;
    private final boolean selected;

    ButtonDrawContextImpl(ShapeManager shapes, Object scope, boolean focused, boolean selected) {
        super(shapes, scope);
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
