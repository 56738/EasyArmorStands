package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.tool.AxisScaleToolSession;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import net.kyori.adventure.text.Component;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;

public class AxisScaleToolLayer extends AxisLineToolLayer {
    public AxisScaleToolLayer(TransactionFactory transactionFactory, Session session, AxisScaleToolSession toolSession, Component name, ShapeColor color, double length, Vector3dc position, Quaterniondc rotation, Axis axis, Vector3dc cursor) {
        super(transactionFactory, session, toolSession, name, color, length, position, rotation, axis, cursor);
    }

    @Override
    protected double getChange(double currentOffset, double initialOffset) {
        if (initialOffset >= 0) {
            initialOffset = Math.max(initialOffset, 0.01);
        } else {
            initialOffset = Math.min(initialOffset, -0.01);
        }
        return currentOffset / initialOffset;
    }
}
