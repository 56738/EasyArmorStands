package me.m56738.easyarmorstands.property.display;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.entity.PlatformDisplay;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionfc;

public class DisplayRightRotationAccessor implements ValueAccessor<Quaternionfc> {
    private final PlatformDisplay entity;

    public DisplayRightRotationAccessor(PlatformDisplay entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull Quaternionfc getValue() {
        return entity.getRightRotation();
    }

    @Override
    public void setValue(@NotNull Quaternionfc value) {
        entity.setRightRotation(value);
        entity.setInterpolationDelay(0);
    }
}
