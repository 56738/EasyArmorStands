package me.m56738.easyarmorstands.editor.tool.mode;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandle;
import me.m56738.easyarmorstands.api.editor.handle.ToolHandleProvider;
import me.m56738.easyarmorstands.api.editor.tool.AxisScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

public class ScaleToolMode implements ToolMode {
    private static final Component NAME = Component.translatable("easyarmorstands.node.scale");

    private ToolContext createContext(ToolProvider provider) {
        return ToolContext.of(provider.getPosition(), provider.getRotation());
    }

    @Override
    public Component name() {
        return NAME;
    }

    @Override
    public List<ToolHandle> createHandles(ToolHandleProvider toolHandleProvider, ToolProvider toolProvider) {
        ToolContext context = createContext(toolProvider);
        List<ToolHandle> handles = new ArrayList<>();
        for (Axis axis : Axis.values()) {
            AxisScaleTool axisScaleTool = toolProvider.scale(context, axis);
            if (axisScaleTool != null) {
                handles.add(toolHandleProvider.axisScale()
                        .setTool(axisScaleTool)
                        .build());
            }
        }
        ScaleTool scaleTool = toolProvider.scale(context);
        if (scaleTool != null) {
            handles.add(toolHandleProvider.scale()
                    .setTool(scaleTool)
                    .setPriority(1)
                    .build());
        }
        return handles;
    }
}
