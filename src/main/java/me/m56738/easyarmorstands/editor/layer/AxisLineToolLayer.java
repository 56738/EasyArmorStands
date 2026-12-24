package me.m56738.easyarmorstands.editor.layer;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.tool.ScalarToolSession;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.util.Cursor3D;
import me.m56738.easyarmorstands.util.EasMath;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public abstract class AxisLineToolLayer extends ToolLayer implements ValueLayer<Double> {
    private final Session session;
    private final ScalarToolSession toolSession;
    private final double length;
    private final Vector3dc position;
    private final Quaterniondc rotation;
    private final Axis axis;
    private final Vector3dc direction;
    private final ShapeColor color;
    private final Vector3d lineCenter = new Vector3d();
    private double lineLength;
    private double lineOffset;
    private double lineWidth;
    private final Cursor3D cursor;
    private final Vector3dc initialCursor;
    private final Vector3d temp = new Vector3d();
    private double initialOffset;
    private boolean hasManualInput;

    public AxisLineToolLayer(TransactionFactory transactionFactory, Session session, ScalarToolSession toolSession, Component name, ShapeColor color, double length, Vector3dc position, Quaterniondc rotation, Axis axis, Vector3dc cursor) {
        super(transactionFactory, session, toolSession, name);
        this.initialCursor = new Vector3d(cursor);
        this.session = session;
        this.toolSession = toolSession;
        this.length = length;
        this.position = new Vector3d(position);
        this.rotation = new Quaterniond(rotation);
        this.axis = axis;
        this.direction = axis.getDirection().rotate(rotation, new Vector3d());
        this.color = color;
        this.cursor = new Cursor3D(session);
    }

    @Override
    public void onOpen() {
        initialOffset = EasMath.getOffsetAlongLine(position, direction, initialCursor);
        cursor.start(initialCursor);

        double scale = session.getScale(position);

        updateShapes(initialOffset, scale);

        hasManualInput = false;
    }

    @Override
    public void update(LayerContext context) {
        if (context.isActive()) {
            cursor.update();

            double scale = session.getScale(EasMath.getClosestPointOnLine(position, direction, session.getEyeRay().origin(), temp));

            if (!hasManualInput) {
                double offset = EasMath.getOffsetAlongLine(position, direction, cursor.get());
                double change = toolSession.snapChange(getChange(offset, initialOffset), session.getSnapper());
                applyChange(writer -> toolSession.setChange(writer, change));
                updateShapes(offset, scale);
            } else {
                updateShapeScales(scale);
            }
        }

        context.line()
                .setCenter(lineCenter)
                .setRotation(rotation)
                .setAxis(axis)
                .setLength(lineLength)
                .setOffset(lineOffset)
                .setWidth(lineWidth)
                .setColor(color);
        if (!hasManualInput) {
            cursor.draw(context);
            context.line()
                    .setFromTo(lineCenter, cursor.get())
                    .setWidth(lineWidth);
        }
        super.update(context);
    }

    private void updateShapes(double offset, double scale) {
        double min = Math.min(0, offset) - length / 2 * scale;
        double max = Math.max(0, offset) + length / 2 * scale;
        position.fma(offset, direction, lineCenter);
        lineLength = max - min;
        lineOffset = min - offset + (max - min) / 2;
        updateShapeScales(scale);
    }

    private void updateShapeScales(double scale) {
        lineWidth = Util.LINE_WIDTH * scale;
    }

    protected abstract double getChange(double currentOffset, double initialOffset);

    @Override
    public Component formatValue(Double value) {
        return Component.text(Util.OFFSET_FORMAT.format(value));
    }

    @Override
    public ArgumentType<Double> getArgumentType() {
        return DoubleArgumentType.doubleArg();
    }

    @Override
    public boolean canSetValue() {
        return toolSession.canSetValue(session.getPlayer());
    }

    @Override
    public void setValue(Double value) throws ValueChangeException {
        performChange(writer -> toolSession.setValue(writer, value));
        hasManualInput = true;
    }
}
