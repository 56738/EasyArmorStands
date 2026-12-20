package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface AxisRotateToolHandleBuilder {
    AxisRotateToolHandleBuilder setTool(AxisRotateTool tool);

    AxisRotateToolHandleBuilder setLength(double length);

    AxisRotateToolHandleBuilder setRadius(double radius);

    AxisRotateToolHandleBuilder setName(Component name);

    AxisRotateToolHandleBuilder setColor(ShapeColor color);

    ToolHandle build();
}
