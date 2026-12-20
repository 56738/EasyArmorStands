package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface MoveToolHandleBuilder {
    MoveToolHandleBuilder setTool(MoveTool tool);

    MoveToolHandleBuilder setName(Component name);

    MoveToolHandleBuilder setColor(ShapeColor color);

    MoveToolHandleBuilder setPriority(int priority);

    ToolHandle build();
}
