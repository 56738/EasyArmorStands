package me.m56738.easyarmorstands.editor.display.layer;

import me.m56738.easyarmorstands.api.editor.Session;
import me.m56738.easyarmorstands.api.editor.context.LayerContext;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.shape.ShapeColor;
import me.m56738.easyarmorstands.api.util.BoundingBox;
import me.m56738.easyarmorstands.editor.layer.PropertyLayer;
import me.m56738.easyarmorstands.platform.api.util.Location;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3dc;

public class DisplayLayer extends PropertyLayer {
    private final Property<Location> locationProperty;
    private final Property<Float> widthProperty;
    private final Property<Float> heightProperty;
    private boolean showBoundingBoxIfInactive;

    public DisplayLayer(Session session, PropertyContainer container) {
        super(container);
        this.locationProperty = container.get(EntityPropertyTypes.LOCATION);
        this.widthProperty = container.get(DisplayPropertyTypes.BOX_WIDTH);
        this.heightProperty = container.get(DisplayPropertyTypes.BOX_HEIGHT);
    }

    @Override
    public void update(@NotNull LayerContext context) {
        float width = widthProperty.getValue();
        float height = heightProperty.getValue();
        if (width != 0 && height != 0 && (context.isActive() || showBoundingBoxIfInactive)) {
            Vector3dc position = locationProperty.getValue().position();
            context.box()
                    .setBoundingBox(BoundingBox.of(position, width, height))
                    .setColor(context.isActive() ? ShapeColor.WHITE : ShapeColor.GRAY);
        }
    }

    public boolean isShowBoundingBoxIfInactive() {
        return showBoundingBoxIfInactive;
    }

    public void setShowBoundingBoxIfInactive(boolean showBoundingBoxIfInactive) {
        this.showBoundingBoxIfInactive = showBoundingBoxIfInactive;
    }
}
