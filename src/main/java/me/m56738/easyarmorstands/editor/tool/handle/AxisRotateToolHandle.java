package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.editor.layer.AxisRotateToolLayer;
import me.m56738.easyarmorstands.editor.tool.button.AxisRotateButton;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;

public class AxisRotateToolHandle extends AbstractToolHandle<AxisRotateTool> {
    private final double radius;
    private final double length;

    public AxisRotateToolHandle(Session session, AxisRotateTool tool, double radius, double length, Component name, ShapeColor color) {
        super(session, name, color, tool);
        this.radius = radius;
        this.length = length;
    }

    @Override
    public Button createButton() {
        return new AxisRotateButton(getSession(), getTool(), radius, getColor());
    }

    @Override
    public Layer createLayer(@Nullable Vector3dc cursor) {
        return new AxisRotateToolLayer(getSession(), getTool(), getTool().start(), radius, length, getName(), getColor(), cursor);
    }
}
