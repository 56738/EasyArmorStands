package me.m56738.easyarmorstands.api.editor.button;

import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.api.util.BoundingBoxProvider;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.function.Consumer;

public final class BoundingBoxButton implements Button {
    private final Session session;
    private final BoundingBoxProvider boxProvider;
    private final PositionProvider positionProvider;
    private final RotationProvider rotationProvider;
    private final Vector3d position = new Vector3d();
    private final Quaterniond rotation = new Quaterniond();
    private double scale;
    private BoundingBox box;

    public BoundingBoxButton(@NotNull Session session, @NotNull BoundingBoxProvider boxProvider, @NotNull PositionProvider positionProvider, @NotNull RotationProvider rotationProvider) {
        this.session = session;
        this.boxProvider = boxProvider;
        this.positionProvider = positionProvider;
        this.rotationProvider = rotationProvider;
    }

    @Override
    public void intersect(@NotNull EyeRay ray, @NotNull Consumer<@NotNull ButtonResult> results) {
        box = BoundingBox.of(boxProvider.getBoundingBox());
        position.set(positionProvider.getPosition());
        rotation.set(rotationProvider.getRotation());
        scale = session.getScale(position);
        Vector3dc intersection = ray.intersectPoint(position, scale);
        if (intersection != null) {
            results.accept(ButtonResult.of(intersection));
        }
        intersection = ray.intersectBox(box);
        if (intersection != null) {
            results.accept(ButtonResult.of(intersection, -1));
        }
    }

    @Override
    public void draw(@NotNull ButtonDrawContext context) {
        ShapeColor color = Button.color(context, ShapeColor.WHITE);
        context.point()
                .setPosition(position)
                .setRotation(rotation)
                .setBillboard(false)
                .setColor(color)
                .setSize(scale / 16);
        if ((context.isFocused() || context.isSelected()) && !box.getMinPosition().equals(box.getMaxPosition())) {
            context.box()
                    .setBoundingBox(box)
                    .setColor(color);
        }
    }
}
