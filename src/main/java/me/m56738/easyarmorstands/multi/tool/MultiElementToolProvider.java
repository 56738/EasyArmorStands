package me.m56738.easyarmorstands.multi.tool;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public class MultiElementToolProvider implements ToolProvider {
    private final Map<Element, ToolProvider> members;
    private final PositionProvider positionProvider;

    public MultiElementToolProvider(Map<Element, ToolProvider> members, PositionProvider positionProvider) {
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
        Map<Element, MoveTool> tools = new LinkedHashMap<>();
        for (Map.Entry<Element, ToolProvider> member : members.entrySet()) {
            MoveTool tool = member.getValue().move(context);
            if (tool == null) {
                return ToolProvider.super.move(context);
            }
            tools.put(member.getKey(), tool);
        }
        return new MultiMoveTool(context, tools);
    }

    @Override
    public @Nullable AxisMoveTool move(ToolContext context, Axis axis) {
        Map<Element, AxisMoveTool> tools = new LinkedHashMap<>();
        for (Map.Entry<Element, ToolProvider> member : members.entrySet()) {
            AxisMoveTool tool = member.getValue().move(context, axis);
            if (tool == null) {
                return ToolProvider.super.move(context, axis);
            }
            tools.put(member.getKey(), tool);
        }
        return new MultiAxisMoveTool(context, axis, tools);
    }

    @Override
    public @Nullable AxisRotateTool rotate(ToolContext context, Axis axis) {
        Map<Element, AxisRotateTool> tools = new LinkedHashMap<>();
        for (Map.Entry<Element, ToolProvider> member : members.entrySet()) {
            AxisRotateTool tool = member.getValue().rotate(context, axis);
            if (tool == null) {
                return ToolProvider.super.rotate(context, axis);
            }
            tools.put(member.getKey(), tool);
        }
        return new MultiAxisRotateTool(context, axis, tools);
    }
}
