package me.m56738.easyarmorstands.editor.button;

import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.BoundingBoxButton;
import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.api.editor.context.ButtonHitContext;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.api.util.BoundingBoxProvider;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class BoundingBoxButtonImpl implements BoundingBoxButton {
    private final Session session;
    private final BoundingBoxProvider boxProvider;
    private final PositionProvider positionProvider;
    private final RotationProvider rotationProvider;
    private final Vector3d position = new Vector3d();
    private final Quaterniond rotation = new Quaterniond();
    private double scale;
    private @Nullable BoundingBox box;

    public BoundingBoxButtonImpl(Session session, BoundingBoxProvider boxProvider, PositionProvider positionProvider, RotationProvider rotationProvider) {
        this.session = session;
        this.boxProvider = boxProvider;
        this.positionProvider = positionProvider;
        this.rotationProvider = rotationProvider;
    }

    @Override
    public void intersect(EyeRay ray, ButtonHitContext hits) {
        box = BoundingBox.of(boxProvider.getBoundingBox());
        position.set(positionProvider.getPosition());
        rotation.set(rotationProvider.getRotation());
        scale = session.getScale(position);
        Vector3dc intersection = ray.intersectPoint(position, scale);
        if (intersection != null) {
            hits.hit(intersection);
        }
        intersection = ray.intersectBox(box);
        if (intersection != null) {
            hits.hit(intersection).setPriority(-1);
        }
    }

    @Override
    public void draw(ButtonDrawContext context) {
        ShapeColor color = context.color(ShapeColor.WHITE);
        context.point()
                .setPosition(position)
                .setRotation(rotation)
                .setBillboard(false)
                .setColor(color)
                .setSize(scale / 16);
        if (box != null && (context.isFocused() || context.isSelected()) && !box.getMinPosition().equals(box.getMaxPosition())) {
            context.box()
                    .setBoundingBox(box)
                    .setColor(color);
        }
    }
}
