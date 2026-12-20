package me.m56738.easyarmorstands.addon.fancyholograms.element;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.util.PositionProvider;
import me.m56738.easyarmorstands.api.util.RotationProvider;
import me.m56738.easyarmorstands.platform.api.util.Location;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3fc;

public class BlockHologramPositionProvider implements PositionProvider {
    private final Property<Location> locationProperty;
    private final Property<Vector3fc> scaleProperty;
    private final RotationProvider rotationProvider;
    private final Vector3d position = new Vector3d();

    public BlockHologramPositionProvider(PropertyContainer properties, RotationProvider rotationProvider) {
        this.locationProperty = properties.get(EntityPropertyTypes.LOCATION);
        this.scaleProperty = properties.get(DisplayPropertyTypes.SCALE);
        this.rotationProvider = rotationProvider;
    }

    @Override
    public Vector3dc getPosition() {
        return position.set(0.5)
                .mul(scaleProperty.getValue())
                .rotate(rotationProvider.getRotation())
                .add(locationProperty.getValue().position());
    }
}
