package me.m56738.easyarmorstands.editor.tool.handle;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.layer.Layer;
import me.m56738.easyarmorstands.api.editor.tool.AxisScaleTool;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.editor.layer.AxisScaleToolLayer;
import net.kyori.adventure.text.Component;
import org.joml.Vector3dc;

public class AxisScaleToolHandle extends AxisToolHandle<AxisScaleTool> {
    public AxisScaleToolHandle(TransactionFactory transactionFactory, Session session, AxisScaleTool tool, double length, Component name, ShapeColor color) {
        super(transactionFactory, session, tool, length, name, color);
    }

    @Override
    public Layer createLayer(Vector3dc cursor) {
        return new AxisScaleToolLayer(getTransactionFactory(), getSession(), getTool().start(), getName(), getColor(), getLength(), getTool().getPosition(), getTool().getRotation(), getTool().getAxis(), cursor);
    }
}
