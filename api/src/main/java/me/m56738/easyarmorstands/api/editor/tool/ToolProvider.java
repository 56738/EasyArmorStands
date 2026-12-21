package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.jspecify.annotations.Nullable;

public interface ToolProvider {
    PositionProvider getPosition();

    RotationProvider getRotation();

    default @Nullable MoveTool move(ToolContext context) {
        return null;
    }

    default @Nullable AxisMoveTool move(ToolContext context, Axis axis) {
        MoveTool moveTool = move(context);
        if (moveTool != null) {
            return new SimpleAxisMoveTool(moveTool, axis);
        }
        return null;
    }

    default @Nullable AxisRotateTool rotate(ToolContext context, Axis axis) {
        return null;
    }

    default @Nullable ScaleTool scale(ToolContext context) {
        return null;
    }

    default @Nullable AxisScaleTool scale(ToolContext context, Axis axis) {
        return null;
    }
}
