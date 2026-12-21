package me.m56738.easyarmorstands.api.editor.tool;

import me.m56738.easyarmorstands.api.Axis;

public interface AxisTool<S extends AxisToolSession> extends PositionedTool<S>, OrientedTool<S> {
    Axis getAxis();
}
