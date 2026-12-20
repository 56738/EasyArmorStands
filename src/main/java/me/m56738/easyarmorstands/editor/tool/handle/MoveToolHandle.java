package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.button.PointButton;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.editor.layer.MoveToolLayer;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3dc;

public class MoveToolHandle extends AbstractToolHandle<MoveTool> {
    private final int priority;

    public MoveToolHandle(Session session, MoveTool tool, Component name, ShapeColor color, int priority) {
        super(session, name, color, tool);
        this.priority = priority;
    }

    @Override
    public Button createButton() {
        PointButton button = new PointButton(getSession(), getTool(), getTool());
        button.setPriority(priority);
        button.setColor(getColor());
        return button;
    }

    @Override
    public Layer createLayer(@Nullable Vector3dc cursor) {
        return new MoveToolLayer(getSession(), getTool().start(), getName(), getTool().getPosition());
    }
}
