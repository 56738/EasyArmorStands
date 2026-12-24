package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.Button;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.editor.layer.MoveToolLayer;
import net.kyori.adventure.text.Component;
import org.joml.Vector3dc;

public class MoveToolHandle extends AbstractToolHandle<MoveTool> {
    private final int priority;

    public MoveToolHandle(TransactionFactory transactionFactory, Session session, MoveTool tool, Component name, ShapeColor color, int priority) {
        super(transactionFactory, session, name, color, tool);
        this.priority = priority;
    }

    @Override
    public Button createButton() {
        return getSession().getButtonFactory().point(getTool(), getTool())
                .setPriority(priority)
                .setColor(getColor());
    }

    @Override
    public Layer createLayer(Vector3dc cursor) {
        return new MoveToolLayer(getTransactionFactory(), getSession(), getTool().start(), getName(), getTool().getPosition());
    }
}
