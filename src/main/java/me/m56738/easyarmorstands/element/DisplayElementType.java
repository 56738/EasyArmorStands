package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.EasyArmorStandsCommon;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformDisplay;
import me.m56738.easyarmorstands.platform.entity.PlatformEntityType;
import me.m56738.easyarmorstands.registry.EntityTypeKeys;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public class DisplayElementType<E extends PlatformDisplay> extends SimpleEntityElementType<E> {
    public DisplayElementType(EasyArmorStandsCommon eas, PlatformEntityType entityType, Class<E> entityClass) {
        super(eas, entityType, entityClass);
    }

    @Override
    protected SimpleEntityElement<E> createInstance(E entity) {
        return new DisplayElement<>(eas, entity, this);
    }

    @Override
    public void applyDefaultProperties(@NotNull PropertyMap properties) {
        super.applyDefaultProperties(properties);
        Property<Location> locationProperty = properties.get(EntityPropertyTypes.LOCATION);
        Location location = locationProperty.getValue().withYaw(0).withPitch(0);
        locationProperty.setValue(location);
        properties.put(DisplayPropertyTypes.INTERPOLATION_DURATION, 3);
        properties.put(DisplayPropertyTypes.TELEPORT_DURATION, 3);
        if (EntityTypeKeys.BLOCK_DISPLAY.equals(getEntityType().key()) && eas.getConfiguration().editor.centeredPivot) {
            properties.put(DisplayPropertyTypes.TRANSLATION, new Vector3f(-0.5f));
        }
    }
}
