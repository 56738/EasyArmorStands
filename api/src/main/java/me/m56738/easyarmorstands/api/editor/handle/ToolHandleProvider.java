package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.NonExtendable
public interface ToolHandleProvider {
    @Contract(pure = true)
    MoveToolHandleBuilder move();

    @Contract(pure = true)
    AxisMoveToolHandleBuilder axisMove();

    @Contract(pure = true)
    ScaleToolHandleBuilder scale();

    @Contract(pure = true)
    AxisScaleToolHandleBuilder axisScale();

    @Contract(pure = true)
    AxisRotateToolHandleBuilder axisRotate();

    @Contract(pure = true)
    ToolHandleSet tools(ToolProvider toolProvider);
}
