package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.PointButton;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.editor.layer.ScaleToolLayer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;

public class ScaleToolHandle extends AbstractToolHandle<ScaleTool> {
    private final int priority;

    public ScaleToolHandle(Session session, ScaleTool tool, Component name, ShapeColor color, int priority) {
        super(session, name, color, tool);
        this.priority = priority;
    }

    @Override
    public Button createButton() {
        PointButton button = new PointButton(getSession(), getTool(), getTool());
        button.setColor(getColor());
        button.setPriority(priority);
        return button;
    }

    @Override
    public Layer createLayer(@Nullable Vector3dc cursor) {
        return new ScaleToolLayer(getSession(), getTool().start(), getName(), getColor(), getTool().getPosition(), cursor);
    }
}
