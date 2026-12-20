package me.m56738.easyarmorstands.editor.tool.mode;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleProvider;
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
    public List<ToolHandle> createHandles(ToolHandleProvider toolHandleProvider, ToolProvider toolProvider) {
        ToolContext context = createContext(toolProvider);
        List<ToolHandle> handles = new ArrayList<>();
        for (Axis axis : Axis.values()) {
            AxisMoveTool axisMoveTool = toolProvider.move(context, axis);
            if (axisMoveTool != null) {
                handles.add(toolHandleProvider.axisMove()
                        .setTool(axisMoveTool)
                        .build());
            }
        }
        MoveTool moveTool = toolProvider.move(context);
        if (moveTool != null) {
            handles.add(toolHandleProvider.move()
                    .setTool(moveTool)
                    .setPriority(1)
                    .build());
        }
        for (Axis axis : Axis.values()) {
            AxisRotateTool axisRotateTool = toolProvider.rotate(context, axis);
            if (axisRotateTool != null) {
                handles.add(toolHandleProvider.axisRotate()
                        .setTool(axisRotateTool)
                        .build());
            }
        }
        return handles;
    }
}
