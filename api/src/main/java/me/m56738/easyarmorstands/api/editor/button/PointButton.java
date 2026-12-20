package me.m56738.easyarmorstands.api.editor.button;

import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.api.shape.PointShape;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.Objects;
import java.util.function.Consumer;

public final class PointButton implements Button {
    private final Session session;
    private final PositionProvider positionProvider;
    private final @Nullable RotationProvider rotationProvider;
    private final Vector3d position = new Vector3d();
    private double scale;
    private ShapeColor color = ShapeColor.WHITE;
    private int priority = 0;

    public PointButton(@NotNull Session session, @NotNull PositionProvider positionProvider, @Nullable RotationProvider rotationProvider) {
        this.session = session;
        this.positionProvider = positionProvider;
        this.rotationProvider = rotationProvider;
    }

    public @NotNull ShapeColor getColor() {
        return color;
    }

    public void setColor(@NotNull ShapeColor color) {
        this.color = Objects.requireNonNull(color);
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    @Override
    public void intersect(@NotNull EyeRay ray, @NotNull Consumer<@NotNull ButtonResult> results) {
        position.set(positionProvider.getPosition());
        scale = session.getScale(position);
        Vector3dc intersection = ray.intersectPoint(position, scale);
        if (intersection != null) {
            results.accept(ButtonResult.of(intersection, priority));
        }
    }

    @Override
    public void draw(@NotNull ButtonDrawContext context) {
        PointShape shape = context.point()
                .setPosition(position)
                .setSize(scale / 16)
                .setColor(Button.color(context, color));
        if (rotationProvider != null) {
            shape.setRotation(rotationProvider.getRotation()).setBillboard(false);
        }
    }
}
