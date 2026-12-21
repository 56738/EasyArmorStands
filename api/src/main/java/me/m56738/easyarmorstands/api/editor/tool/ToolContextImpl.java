package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;

class ToolContextImpl implements ToolContext {
    private final PositionProvider positionProvider;
    private final RotationProvider rotationProvider;

    ToolContextImpl(
            PositionProvider positionProvider,
            RotationProvider rotationProvider) {
        this.positionProvider = positionProvider;
        this.rotationProvider = rotationProvider;
    }

    @Override
    public PositionProvider getPosition() {
        return positionProvider;
    }

    @Override
    public RotationProvider getRotation() {
        return rotationProvider;
    }
}
