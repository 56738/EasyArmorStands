package me.m56738.easyarmorstands.editor.tool;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.jspecify.annotations.Nullable;

public class DelegateToolProvider implements ToolProvider {
    private final ToolProvider toolProvider;
    private final PositionProvider positionProvider;
    private final RotationProvider rotationProvider;

    public DelegateToolProvider(ToolProvider toolProvider, PositionProvider positionProvider, RotationProvider rotationProvider) {
        this.toolProvider = toolProvider;
        if (positionProvider != null) {
            this.positionProvider = positionProvider;
        } else {
            this.positionProvider = toolProvider.getPosition();
        }
        if (rotationProvider != null) {
            this.rotationProvider = rotationProvider;
        } else {
            this.rotationProvider = toolProvider.getRotation();
        }
    }

    @Override
    public PositionProvider getPosition() {
        return positionProvider;
    }

    @Override
    public RotationProvider getRotation() {
        return rotationProvider;
    }

    @Override
    public @Nullable MoveTool move(ToolContext context) {
        return toolProvider.move(context);
    }

    @Override
    public @Nullable AxisMoveTool move(ToolContext context, Axis axis) {
        return toolProvider.move(context, axis);
    }

    @Override
    public @Nullable AxisRotateTool rotate(ToolContext context, Axis axis) {
        return toolProvider.rotate(context, axis);
    }

    @Override
    public @Nullable ScaleTool scale(ToolContext context) {
        return toolProvider.scale(context);
    }

    @Override
    public @Nullable AxisScaleTool scale(ToolContext context, Axis axis) {
        return toolProvider.scale(context, axis);
    }
}
