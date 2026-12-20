package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.tool.AxisMoveTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface AxisMoveToolHandleBuilder {
    AxisMoveToolHandleBuilder setTool(AxisMoveTool moveAxis);

    AxisMoveToolHandleBuilder setLength(double length);

    AxisMoveToolHandleBuilder setName(Component name);

    AxisMoveToolHandleBuilder setColor(ShapeColor color);

    ToolHandle build();
}
