package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ScaleToolHandleBuilder {
    ScaleToolHandleBuilder setTool(ScaleTool tool);

    ScaleToolHandleBuilder setName(Component name);

    ScaleToolHandleBuilder setColor(ShapeColor color);

    ScaleToolHandleBuilder setPriority(int priority);

    ToolHandle build();
}
