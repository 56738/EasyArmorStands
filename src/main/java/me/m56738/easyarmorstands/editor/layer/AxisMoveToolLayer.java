package me.m56738.easyarmorstands.editor.layer;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.tool.AxisMoveToolSession;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.transaction.TransactionFactory;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import net.kyori.adventure.text.Component;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;

public class AxisMoveToolLayer extends AxisLineToolLayer {
    private final Session session;

    public AxisMoveToolLayer(TransactionFactory transactionFactory, Session session, AxisMoveToolSession toolSession, Component name, ShapeColor color, double length, Vector3dc position, Quaterniondc rotation, Axis axis, Vector3dc cursor) {
        super(transactionFactory, session, toolSession, name, color, length, position, rotation, axis, cursor);
        this.session = session;
    }

    @Override
    public boolean canSetValue() {
        return super.canSetValue() && PlatformTypes.internal(session.getPlayer()).hasPermission(Permissions.POSITION);
    }

    @Override
    protected double getChange(double currentOffset, double initialOffset) {
        return currentOffset - initialOffset;
    }
}
