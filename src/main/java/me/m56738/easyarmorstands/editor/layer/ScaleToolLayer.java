package me.m56738.easyarmorstands.editor.layer;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.editor.tool.ScaleToolSession;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.editor.input.tool.ActivateInput;
import me.m56738.easyarmorstands.message.Message;
import me.m56738.easyarmorstands.util.Cursor3D;
import me.m56738.easyarmorstands.util.Util;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class ScaleToolLayer extends ToolLayer implements ValueLayer<Double> {
    private static final double ACTIVATION_DISTANCE = 0.2;
    protected final Session session;
    protected final ScaleToolSession toolSession;
    private final Vector3dc position;
    private final @Nullable Vector3dc initialCursor;
    private final ShapeColor color;
    private final Cursor3D cursor;
    private final Vector3d delta = new Vector3d();
    private final Vector3d cursorLineEnd = new Vector3d();
    private ShapeColor cursorLineColor = ShapeColor.GRAY;
    private double distance;
    private double initialDistance;
    private boolean canActivate;
    private boolean active;
    private boolean hasManualInput;

    public ScaleToolLayer(Session session, ScaleToolSession toolSession, Component name, ShapeColor color, Vector3dc position, @Nullable Vector3dc cursor) {
        super(session, toolSession, name);
        this.session = session;
        this.toolSession = toolSession;
        this.position = new Vector3d(position);
        this.initialCursor = cursor != null ? new Vector3d(cursor) : null;
        this.color = color;
        this.cursor = new Cursor3D(session);
    }

    public void activate() {
        initialDistance = distance;
        active = true;
        canActivate = false;
        cursorLineColor = color;
    }

    @Override
    public void onOpen() {
        cursor.start(initialCursor != null ? initialCursor : session.eyeRay().point(1));
        distance = cursor.get().distance(position);

        cursorLineColor = ShapeColor.GRAY;
        cursorLineEnd.set(cursor.get());
    }

    @Override
    public void update(@NotNull LayerContext context) {
        if (hasManualInput) {
            super.update(context);
            return;
        }

        if (!context.isActive()) {
            draw(context);
            return;
        }

        cursor.update();
        cursor.get().sub(position, delta);
        distance = delta.length();

        if (active) {
            double change = toolSession.snapChange(distance / initialDistance, session.snapper());
            distance = change * initialDistance;
            applyChange(() -> toolSession.setChange(change));
            delta.normalize(distance); // adjust the length of delta to the snapped value
        } else {
            canActivate = distance > ACTIVATION_DISTANCE;
            cursorLineColor = canActivate ? ShapeColor.GRAY : ShapeColor.RED;
        }

        if (canActivate) {
            context.input(new ActivateInput(this));
        }

        delta.add(position, cursorLineEnd);
        draw(context);
        super.update(context);
    }

    private void draw(LayerContext context) {
        cursor.draw(context);
        context.line()
                .setFromTo(position, cursorLineEnd)
                .setColor(cursorLineColor);
    }

    @Override
    protected void updateActionBar(@NotNull LayerContext context) {
        if (!active && !hasManualInput) {
            if (canActivate) {
                context.actionBar(Message.component("easyarmorstands.node.scale.right-click"));
            } else {
                context.actionBar(Message.error("easyarmorstands.node.scale.too-close"));
            }
            return;
        }
        super.updateActionBar(context);
    }

    @Override
    protected boolean canConfirm() {
        return active;
    }

    @Override
    public Component formatValue(Double value) {
        return Component.text(Util.OFFSET_FORMAT.format(value));
    }

    @Override
    public ArgumentType<Double> getArgumentType() {
        return DoubleArgumentType.doubleArg(0);
    }

    @Override
    public boolean canSetValue() {
        return toolSession.canSetValue(session.player());
    }

    @Override
    public void setValue(Double value) throws ValueChangeException {
        toolSession.setValue(value);
        hasManualInput = true;
    }
}
