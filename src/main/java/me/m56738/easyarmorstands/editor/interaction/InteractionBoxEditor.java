package me.m56738.easyarmorstands.editor.interaction;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.editor.box.AbstractBoundingBoxEditorSession;
import me.m56738.easyarmorstands.editor.box.BoundingBoxEditor;
import me.m56738.easyarmorstands.editor.box.BoundingBoxEditorSession;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import me.m56738.easyarmorstands.platform.api.util.Location;
import org.joml.Vector3d;
import org.joml.Vector3dc;

public class InteractionBoxEditor implements BoundingBoxEditor {
    private final PropertyContainer properties;
    private final Property<Location> locationProperty;
    private final Property<Float> widthProperty;
    private final Property<Float> heightProperty;

    public InteractionBoxEditor(PropertyContainer properties) {
        this.properties = properties;
        this.locationProperty = properties.get(EntityPropertyTypes.LOCATION);
        this.widthProperty = properties.get(DisplayPropertyTypes.BOX_WIDTH);
        this.heightProperty = properties.get(DisplayPropertyTypes.BOX_HEIGHT);
    }

    @Override
    public BoundingBox getBoundingBox() {
        return BoundingBox.of(
                locationProperty.getValue().position(),
                (double) widthProperty.getValue(),
                (double) heightProperty.getValue());
    }

    @Override
    public boolean canMove(Player player) {
        return locationProperty.getDefinition().canChange(player);
    }

    @Override
    public boolean canResize(Player player) {
        return widthProperty.getDefinition().canChange(player) && heightProperty.getDefinition().canChange(player);
    }

    @Override
    public BoundingBoxEditorSession start() {
        return new SessionImpl();
    }

    private class SessionImpl extends AbstractBoundingBoxEditorSession {
        private final Location originalLocation;
        private final float originalWidth;
        private final float originalHeight;

        private SessionImpl() {
            super(properties);
            this.originalLocation = locationProperty.getValue();
            this.originalWidth = widthProperty.getValue();
            this.originalHeight = heightProperty.getValue();
        }

        @Override
        public BoundingBox getBoundingBox() {
            return InteractionBoxEditor.this.getBoundingBox();
        }

        @Override
        public void setCenter(PropertyWriter writer, Vector3dc center) throws ValueChangeException {
            Vector3d delta = center.sub(0, getHeight() / 2, 0, new Vector3d()).sub(originalLocation.position());
            Location location = originalLocation.withPosition(originalLocation.position().add(delta, new Vector3d()));
            writer.set(locationProperty, location);
        }

        @Override
        public float getWidth() {
            return widthProperty.getValue();
        }

        @Override
        public void setWidth(PropertyWriter writer, float width) throws ValueChangeException {
            writer.set(widthProperty, width);
        }

        @Override
        public float getHeight() {
            return heightProperty.getValue();
        }

        @Override
        public void setHeight(PropertyWriter writer, float height) throws ValueChangeException {
            writer.set(heightProperty, height);
        }
    }
}
