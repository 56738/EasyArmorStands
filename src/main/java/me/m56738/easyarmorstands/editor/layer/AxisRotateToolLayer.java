package me.m56738.easyarmorstands.editor.layer;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateToolSession;
import me.m56738.easyarmorstands.api.property.TransactionFactory;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.util.Cursor2D;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import org.joml.Quaterniond;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class AxisRotateToolLayer extends ToolLayer implements ValueLayer<Double> {
    private final Session session;
    private final AxisRotateToolSession toolSession;
    private final double radius;
    private final double length;
    private final AxisRotateTool tool;
    private final ShapeColor color;
    private final Quaterniondc rotation;
    private final Vector3d currentNormal = new Vector3d();
    private final Quaterniond currentRotation = new Quaterniond();
    private final Axis axis;
    private final Cursor2D cursor;
    private final Vector3dc position;
    private final Vector3dc initialCursor;
    private final Vector3dc direction;
    private final Vector3d initialOffset = new Vector3d();
    private final Vector3d currentOffset = new Vector3d();
    private final Vector3d snappedCursor = new Vector3d();
    private double scale;
    private boolean valid;
    private boolean hasManualInput;

    public AxisRotateToolLayer(TransactionFactory transactionFactory, Session session, AxisRotateTool tool, AxisRotateToolSession toolSession, double radius, double length, Component name, ShapeColor color, Vector3dc cursor) {
        super(transactionFactory, session, toolSession, name);
        this.initialCursor = new Vector3d(cursor);
        this.session = session;
        this.toolSession = toolSession;
        this.radius = radius;
        this.length = length;
        this.color = color;
        this.tool = tool;
        this.rotation = new Quaterniond(tool.getRotation());
        this.axis = tool.getAxis();
        this.cursor = new Cursor2D(session);
        this.position = new Vector3d(tool.getPosition());
        this.direction = axis.getDirection().rotate(rotation, new Vector3d());
    }

    @Override
    public void onOpen() {
        cursor.start(position, initialCursor, direction);
        snappedCursor.set(cursor.get());
        scale = session.getScale(position);
        valid = false;
        hasManualInput = false;
    }

    @Override
    public void update(LayerContext context) {
        if (context.isActive()) {
            updateTool();
        }
        // Follow tilts of the circle, but not the spin around its axis, which looks odd with fast rotations.
        // The button draws the full rotation once this layer is closed.
        Vector3dc currentPosition = tool.getPosition();
        axis.getDirection().rotate(tool.getRotation(), currentNormal);
        currentRotation.rotationTo(direction, currentNormal).mul(rotation);
        double width = Util.LINE_WIDTH * scale;
        context.circle()
                .setCenter(currentPosition)
                .setRotation(currentRotation)
                .setAxis(axis)
                .setRadius(radius * scale)
                .setWidth(width)
                .setColor(color);
        context.line()
                .setCenter(currentPosition)
                .setRotation(currentRotation)
                .setAxis(axis)
                .setLength(length * scale)
                .setWidth(width)
                .setColor(color);
        if (!hasManualInput) {
            cursor.draw(context);
            context.line()
                    .setFromTo(position, snappedCursor)
                    .setWidth(width);
        }
        super.update(context);
    }

    private void updateTool() {
        cursor.update();

        scale = session.getScale(position);

        if (!hasManualInput) {
            Vector3dc cursorPosition = cursor.get();
            cursorPosition.sub(position, currentOffset);

            double angle;
            if (valid) {
                angle = initialOffset.angleSigned(currentOffset, direction);
                angle = toolSession.snapChange(angle, session.getSnapper());
            } else {
                angle = 0;
                double minOffset = 0.2;
                if (currentOffset.lengthSquared() >= minOffset * minOffset) {
                    initialOffset.set(currentOffset);
                    valid = true;
                }
            }

            initialOffset.rotateAxis(angle, direction.x(), direction.y(), direction.z(), snappedCursor)
                    .normalize(currentOffset.length())
                    .add(position);

            double finalAngle = angle;
            applyChange(writer -> toolSession.setChange(writer, finalAngle));
        }
    }

    @Override
    public Component formatValue(Double value) {
        return Util.formatDegrees(value);
    }

    @Override
    public ArgumentType<Double> getArgumentType() {
        return DoubleArgumentType.doubleArg(-360, 360);
    }

    @Override
    public boolean canSetValue() {
        return toolSession.canSetValue(session.getPlayer());
    }

    @Override
    public void setValue(Double value) throws ValueChangeException {
        performChange(writer -> toolSession.setValue(writer, Math.toRadians(value)));
        hasManualInput = true;
    }
}
