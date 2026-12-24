package me.m56738.easyarmorstands.editor.tool;

import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveToolSession;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.util.EasFormat;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;
import org.joml.Quaterniondc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class LocationMoveTool implements MoveTool {
    private final ToolContext context;
    private final PropertyContainer properties;
    private final Property<Location> locationProperty;

    public LocationMoveTool(ToolContext context, PropertyContainer properties, Property<Location> locationProperty) {
        this.context = context;
        this.properties = properties;
        this.locationProperty = locationProperty;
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
    public MoveToolSession start() {
        return new SessionImpl();
    }

    @Override
    public boolean canUse(Player player) {
        return locationProperty.getDefinition().canChange(player);
    }

    private class SessionImpl implements MoveToolSession {
        private final Location originalLocation;
        private final Vector3d offset = new Vector3d();

        public SessionImpl() {
            this.originalLocation = locationProperty.getValue();
        }

        @Override
        public void setChange(PropertyWriter writer, Vector3dc change) throws ValueChangeException {
            Vector3d position = new Vector3d(originalLocation.position());
            position.add(change.x(), change.y(), change.z());
            writer.set(locationProperty, originalLocation.withPosition(position));
            this.offset.set(change);
        }

        @Override
        public void snapChange(Vector3d change, Snapper context) {
            change.add(originalLocation.position());
            context.snapPosition(change);
            change.sub(originalLocation.position());
        }

        @Override
        public Vector3dc getPosition() {
            return locationProperty.getValue().position();
        }

        @Override
        public void setPosition(PropertyWriter writer, Vector3dc position) throws ValueChangeException {
            setChange(writer, position.sub(originalLocation.position(), new Vector3d()));
        }

        @Override
        public boolean isValid() {
            return properties.isValid();
        }

        @Override
        public @Nullable Component getStatus() {
            return EasFormat.formatLocation(locationProperty.getValue());
        }

        @Override
        public @Nullable Component getDescription() {
            Component value = EasFormat.formatLocation(locationProperty.getValue());
            return Component.translatable("easyarmorstands.history.move", value);
        }
    }
}
