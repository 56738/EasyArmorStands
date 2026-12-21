package me.m56738.easyarmorstands.editor.tool;

import me.m56738.easyarmorstands.api.editor.Snapper;
import me.m56738.easyarmorstands.api.editor.tool.MoveTool;
import me.m56738.easyarmorstands.api.editor.tool.MoveToolSession;
import me.m56738.easyarmorstands.api.editor.tool.ToolContext;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.util.EasFormat;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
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
    public @NotNull Vector3dc getPosition() {
        return context.getPosition().getPosition();
    }

    @Override
    public @NotNull Quaterniondc getRotation() {
        return context.getRotation().getRotation();
    }

    @Override
    public @NotNull MoveToolSession start() {
        return new SessionImpl();
    }

    @Override
    public boolean canUse(@NotNull Player player) {
        return locationProperty.canChange(player);
    }

    private class SessionImpl implements MoveToolSession {
        private final Location originalLocation;
        private final Vector3d offset = new Vector3d();

        public SessionImpl() {
            this.originalLocation = locationProperty.getValue();
        }

        @Override
        public void setChange(@NotNull Vector3dc change) throws ValueChangeException {
            this.offset.set(change);
            Vector3d position = new Vector3d(originalLocation.position());
            position.add(change.x(), change.y(), change.z());
            locationProperty.setValue(originalLocation.withPosition(position));
        }

        @Override
        public void snapChange(@NotNull Vector3d change, @NotNull Snapper context) {
            change.add(originalLocation.position());
            context.snapPosition(change);
            change.sub(originalLocation.position());
        }

        @Override
        public @NotNull Vector3dc getPosition() {
            return locationProperty.getValue().position();
        }

        @Override
        public void setPosition(@NotNull Vector3dc position) throws ValueChangeException {
            setChange(position.sub(originalLocation.position(), offset));
        }

        @Override
        public void revert() throws ValueChangeException {
            locationProperty.setValue(originalLocation);
        }

        @Override
        public void commit(@Nullable Component description) {
            properties.commit(description);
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
