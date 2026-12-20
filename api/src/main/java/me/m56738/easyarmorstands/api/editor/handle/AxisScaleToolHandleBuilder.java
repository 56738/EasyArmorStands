package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.tool.AxisScaleTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface AxisScaleToolHandleBuilder {
    AxisScaleToolHandleBuilder setTool(AxisScaleTool tool);

    AxisScaleToolHandleBuilder setLength(double length);

    AxisScaleToolHandleBuilder setName(Component name);

    AxisScaleToolHandleBuilder setColor(ShapeColor color);

    ToolHandle build();
}
