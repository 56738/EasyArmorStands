package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.AxisScaleTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.editor.layer.AxisScaleToolLayer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;

public class AxisScaleToolHandle extends AxisToolHandle<AxisScaleTool> {
    public AxisScaleToolHandle(Session session, AxisScaleTool tool, double length, Component name, ShapeColor color) {
        super(session, tool, length, name, color);
    }

    @Override
    public Layer createLayer(@Nullable Vector3dc cursor) {
        return new AxisScaleToolLayer(getSession(), getTool().start(), getName(), getColor(), getLength(), getTool().getPosition(), getTool().getRotation(), getTool().getAxis(), cursor);
    }
}
