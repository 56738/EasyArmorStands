package me.m56738.easyarmorstands.editor.tool;

import me.m56738.easyarmorstands.api.Axis;
import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateTool;
import me.m56738.easyarmorstands.api.editor.tool.AxisRotateToolSession;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.util.EasFormat;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class LocationPitchRotateTool implements AxisRotateTool {
    private final ToolContext context;
    private final Property<Vector3dc> positionProperty;
    private final Property<Float> pitchProperty;

    public LocationPitchRotateTool(ToolContext context, Property<Vector3dc> positionProperty, Property<Float> pitchProperty) {
        this.context = context;
        this.positionProperty = positionProperty;
        this.pitchProperty = pitchProperty;
    }

    @Override
    public Vector3dc getPosition() {
        return context.getPosition().getPosition();
    }

    @Override
    public Quaterniondc getRotation() {
        return context.getRotation().getRotation();
    }

    @Override
    public Axis getAxis() {
        return Axis.X;
    }

    @Override
    public AxisRotateToolSession start() {
        return new SessionImpl();
    }

    @Override
    public boolean canUse(Player player) {
        return positionProperty.getDefinition().canChange(player) && pitchProperty.getDefinition().canChange(player);
    }

    private class SessionImpl implements AxisRotateToolSession {
        private final Vector3dc originalPosition;
        private final float originalPitch;
        private final Vector3dc originalOffset;
        private final Vector3dc direction;
        private final Vector3d offsetChange = new Vector3d();

        public SessionImpl() {
            this.originalPosition = new Vector3d(positionProperty.getValue());
            this.originalPitch = pitchProperty.getValue();
            this.originalOffset = originalPosition.sub(getPosition(), new Vector3d());
            this.direction = getAxis().getDirection().rotate(getRotation(), new Vector3d());
        }

        @Override
        public void setChange(PropertyWriter writer, double change) throws ValueChangeException {
            originalOffset.rotateAxis(change,
                            direction.x(),
                            direction.y(),
                            direction.z(), offsetChange)
                    .sub(originalOffset);

            Vector3d position = new Vector3d(originalPosition);
            position.add(offsetChange.x(), offsetChange.y(), offsetChange.z());
            float pitch = originalPitch + (float) Math.toDegrees(change);
            writer.batch(batch -> {
                batch.set(positionProperty, position);
                batch.set(pitchProperty, pitch);
            });
        }

        @Override
        public double snapChange(double change, Snapper context) {
            double original = Math.toRadians(originalPitch);
            change += original;
            change = context.snapAngle(change);
            change -= original;
            return change;
        }

        @Override
        public void setValue(PropertyWriter writer, double value) throws ValueChangeException {
            setChange(writer, value - Math.toRadians(originalPitch));
        }

        @Override
        public @Nullable Component getStatus() {
            return EasFormat.formatDegrees(pitchProperty.getValue());
        }

        @Override
        public @Nullable Component getDescription() {
            return Component.translatable("easyarmorstands.history.rotate-pitch");
        }
    }
}
