package me.m56738.easyarmorstands.api.editor.node;

import me.m56738.easyarmorstands.api.editor.context.LayerContext;

class EmptyNodeImpl implements Node {
    public static final EmptyNodeImpl INSTANCE = new EmptyNodeImpl();

    @Override
    public void update(LayerContext context) {
    }
}
