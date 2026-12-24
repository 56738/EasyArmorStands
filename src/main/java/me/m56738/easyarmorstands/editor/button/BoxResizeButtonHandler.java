package me.m56738.easyarmorstands.editor.button;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandler;
import me.m56738.easyarmorstands.api.editor.button.ButtonHandlerContext;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.editor.input.SelectLayerInput;
import me.m56738.easyarmorstands.editor.layer.AxisMoveToolLayer;
import net.kyori.adventure.text.Component;
import org.joml.Vector3dc;

public class BoxResizeButtonHandler implements ButtonHandler {
    private final TransactionFactory transactionFactory;
    private final Session session;
    private final Component name;
    private final ShapeColor color;
    private final AxisMoveTool tool;

    public BoxResizeButtonHandler(TransactionFactory transactionFactory, Session session, Component name, ShapeColor color, AxisMoveTool tool) {
        this.transactionFactory = transactionFactory;
        this.session = session;
        this.name = name;
        this.color = color;
        this.tool = tool;
    }

    @Override
    public Component getName() {
        return name;
    }

    @Override
    public void onUpdate(ButtonHandlerContext context) {
        Vector3dc cursor = context.getCursor();
        context.addInput(new SelectLayerInput(session, () -> createLayer(cursor)));
    }

    private Layer createLayer(Vector3dc cursor) {
        return new AxisMoveToolLayer(transactionFactory, session, tool.start(), name, color, 3, tool.getPosition(), tool.getRotation(), tool.getAxis(), cursor);
    }
}
