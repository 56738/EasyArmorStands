package me.m56738.easyarmorstands.property.display;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.type.DisplayPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.platform.entity.PlatformDisplay;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionfc;

public class DisplayLeftRotationProperty implements Property<Quaternionfc> {
    private final PlatformDisplay entity;

    public DisplayLeftRotationProperty(PlatformDisplay entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull PropertyType<Quaternionfc> getType() {
        return DisplayPropertyTypes.LEFT_ROTATION;
    }

    @Override
    public @NotNull Quaternionfc getValue() {
        return entity.getLeftRotation();
    }

    @Override
    public boolean setValue(@NotNull Quaternionfc value) {
        entity.setLeftRotation(value);
        entity.setInterpolationDelay(0);
        return true;
    }
}
