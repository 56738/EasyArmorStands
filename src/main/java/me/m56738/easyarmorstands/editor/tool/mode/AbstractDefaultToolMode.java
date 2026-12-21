package me.m56738.easyarmorstands.editor.tool.mode;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleFactory;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractDefaultToolMode implements ToolMode {
    protected abstract ToolContext createContext(ToolProvider provider);

    @Override
    public List<ToolHandle> createHandles(ToolHandleFactory toolHandleFactory, ToolProvider toolProvider) {
        ToolContext context = createContext(toolProvider);
        List<ToolHandle> handles = new ArrayList<>();
        for (Axis axis : Axis.values()) {
            AxisMoveTool axisMoveTool = toolProvider.move(context, axis);
            if (axisMoveTool != null) {
                handles.add(toolHandleFactory.axisMove()
                        .setTool(axisMoveTool)
                        .build());
            }
        }
        MoveTool moveTool = toolProvider.move(context);
        if (moveTool != null) {
            handles.add(toolHandleFactory.move()
                    .setTool(moveTool)
                    .setPriority(1)
                    .build());
        }
        for (Axis axis : Axis.values()) {
            AxisRotateTool axisRotateTool = toolProvider.rotate(context, axis);
            if (axisRotateTool != null) {
                handles.add(toolHandleFactory.axisRotate()
                        .setTool(axisRotateTool)
                        .build());
            }
        }
        return handles;
    }
}
