package me.m56738.easyarmorstands.api.editor.handle;

import me.m56738.easyarmorstands.api.editor.tool.ToolProvider;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ToolHandleProvider {
    MoveToolHandleBuilder move();

    AxisMoveToolHandleBuilder axisMove();

    ScaleToolHandleBuilder scale();

    AxisScaleToolHandleBuilder axisScale();

    AxisRotateToolHandleBuilder axisRotate();

    ToolHandleSet tools(ToolProvider toolProvider);
}
