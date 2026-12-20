package me.m56738.easyarmorstands.editor.interaction;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.editor.box.AbstractBoundingBoxEditorSession;
import me.m56738.easyarmorstands.editor.box.BoundingBoxEditor;
import me.m56738.easyarmorstands.editor.box.BoundingBoxEditorSession;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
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
    public boolean canMove(PlatformPlayer player) {
        return locationProperty.canChange(player);
    }

    @Override
    public boolean canResize(PlatformPlayer player) {
        return widthProperty.canChange(player) && heightProperty.canChange(player);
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
        public void setCenter(Vector3dc center) throws ValueChangeException {
            Vector3d delta = center.sub(0, getHeight() / 2, 0, new Vector3d()).sub(originalLocation.position());
            Location location = originalLocation.withPosition(originalLocation.position().add(delta, new Vector3d()));
            locationProperty.setValue(location);
        }

        @Override
        public float getWidth() {
            return widthProperty.getValue();
        }

        @Override
        public void setWidth(float width) throws ValueChangeException {
            widthProperty.setValue(width);
        }

        @Override
        public float getHeight() {
            return heightProperty.getValue();
        }

        @Override
        public void setHeight(float height) throws ValueChangeException {
            heightProperty.setValue(height);
        }

        @Override
        public void revert() throws ValueChangeException {
            locationProperty.setValue(originalLocation);
            widthProperty.setValue(originalWidth);
            heightProperty.setValue(originalHeight);
        }
    }
}
