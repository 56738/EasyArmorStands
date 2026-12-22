package me.m56738.easyarmorstands.multi.tool;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class MultiElementToolProvider implements ToolProvider {
    private final Collection<ToolProvider> members;
    private final PositionProvider positionProvider;

    public MultiElementToolProvider(Collection<ToolProvider> members, PositionProvider positionProvider) {
        this.members = members;
        this.positionProvider = positionProvider;
    }

    @Override
    public PositionProvider getPosition() {
        return positionProvider;
    }

    @Override
    public RotationProvider getRotation() {
        return RotationProvider.identity();
    }

    @Override
    public @Nullable MoveTool move(ToolContext context) {
        List<MoveTool> tools = new ArrayList<>();
        for (ToolProvider member : members) {
            MoveTool tool = member.move(context);
            if (tool == null) {
                return ToolProvider.super.move(context);
            }
            tools.add(tool);
        }
        return new MultiMoveTool(context, tools);
    }

    @Override
    public @Nullable AxisMoveTool move(ToolContext context, Axis axis) {
        List<AxisMoveTool> tools = new ArrayList<>();
        for (ToolProvider member : members) {
            AxisMoveTool tool = member.move(context, axis);
            if (tool == null) {
                return ToolProvider.super.move(context, axis);
            }
            tools.add(tool);
        }
        return new MultiAxisMoveTool(context, axis, tools);
    }

    @Override
    public @Nullable AxisRotateTool rotate(ToolContext context, Axis axis) {
        List<AxisRotateTool> tools = new ArrayList<>();
        for (ToolProvider member : members) {
            AxisRotateTool tool = member.rotate(context, axis);
            if (tool == null) {
                return ToolProvider.super.rotate(context, axis);
            }
            tools.add(tool);
        }
        return new MultiAxisRotateTool(context, axis, tools);
    }
}
