package me.m56738.easyarmorstands.editor.button;

import me.m56738.easyarmorstands.api.editor.EyeRay;
import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.button.PointButton;
import me.m56738.easyarmorstands.api.editor.context.ButtonDrawContext;
import me.m56738.easyarmorstands.api.editor.context.ButtonHitContext;
import me.m56738.easyarmorstands.api.shape.PointShape;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

@NullMarked
public class PointButtonImpl implements PointButton {
    private final Session session;
    private final PositionProvider positionProvider;
    private final @Nullable RotationProvider rotationProvider;
    private final Vector3d position = new Vector3d();
    private double scale;
    private ShapeColor color = ShapeColor.WHITE;
    private int priority = 0;

    public PointButtonImpl(Session session, PositionProvider positionProvider, @Nullable RotationProvider rotationProvider) {
        this.session = session;
        this.positionProvider = positionProvider;
        this.rotationProvider = rotationProvider;
    }

    @Override
    public PointButton setColor(ShapeColor color) {
        this.color = Objects.requireNonNull(color);
        return this;
    }

    @Override
    public PointButton setPriority(int priority) {
        this.priority = priority;
        return this;
    }

    @Override
    public void intersect(EyeRay ray, ButtonHitContext hits) {
        position.set(positionProvider.getPosition());
        scale = session.getScale(position);
        Vector3dc intersection = ray.intersectPoint(position, scale);
        if (intersection != null) {
            hits.hit(intersection).setPriority(priority);
        }
    }

    @Override
    public void draw(ButtonDrawContext context) {
        PointShape shape = context.point()
                .setPosition(position)
                .setSize(scale / 16)
                .setColor(context.color(color));
        if (rotationProvider != null) {
            shape.setRotation(rotationProvider.getRotation()).setBillboard(false);
        }
    }
}
