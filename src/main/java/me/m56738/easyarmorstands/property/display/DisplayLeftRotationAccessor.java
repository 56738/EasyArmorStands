package me.m56738.easyarmorstands.property.display;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.entity.PlatformDisplay;
import org.joml.Quaternionfc;

public class DisplayLeftRotationAccessor implements ValueAccessor<Quaternionfc> {
    private final PlatformDisplay entity;

    public DisplayLeftRotationAccessor(PlatformDisplay entity) {
        this.entity = entity;
    }

    @Override
    public Quaternionfc getValue() {
        return entity.getLeftRotation();
    }

    @Override
    public void setValue(Quaternionfc value) {
        entity.setLeftRotation(value);
        entity.setInterpolationDelay(0);
    }
}
