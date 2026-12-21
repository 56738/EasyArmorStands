package me.m56738.easyarmorstands.property.display;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.entity.PlatformDisplay;
import org.joml.Vector3fc;

public class DisplayScaleAccessor implements ValueAccessor<Vector3fc> {
    private final PlatformDisplay entity;

    public DisplayScaleAccessor(PlatformDisplay entity) {
        this.entity = entity;
    }

    @Override
    public Vector3fc getValue() {
        return entity.getScale();
    }

    @Override
    public void setValue(Vector3fc value) {
        entity.setScale(value);
        entity.setInterpolationDelay(0);
    }
}
