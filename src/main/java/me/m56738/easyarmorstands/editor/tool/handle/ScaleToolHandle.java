package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.ScaleTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.editor.layer.ScaleToolLayer;
import net.kyori.adventure.text.Component;
import org.joml.Vector3dc;

public class ScaleToolHandle extends AbstractToolHandle<ScaleTool> {
    private final int priority;

    public ScaleToolHandle(TransactionFactory transactionFactory, Session session, ScaleTool tool, Component name, ShapeColor color, int priority) {
        super(transactionFactory, session, name, color, tool);
        this.priority = priority;
    }

    @Override
    public Button createButton() {
        return getSession().getButtonFactory().point(getTool(), getTool())
                .setColor(getColor())
                .setPriority(priority);
    }

    @Override
    public Layer createLayer(Vector3dc cursor) {
        return new ScaleToolLayer(getTransactionFactory(), getSession(), getTool().start(), getName(), getColor(), getTool().getPosition(), cursor);
    }
}
