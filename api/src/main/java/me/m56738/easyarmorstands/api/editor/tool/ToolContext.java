package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;

public interface ToolContext {
    static ToolContext of(
            PositionProvider positionProvider,
            RotationProvider rotationProvider) {
        return new ToolContextImpl(positionProvider, rotationProvider);
    }

    static ToolContext of(PositionProvider positionProvider) {
        return ToolContext.of(positionProvider, RotationProvider.identity());
    }

    PositionProvider getPosition();

    RotationProvider getRotation();
}
