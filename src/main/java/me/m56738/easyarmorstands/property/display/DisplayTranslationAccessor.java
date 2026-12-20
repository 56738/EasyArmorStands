package me.m56738.easyarmorstands.property.display;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.entity.PlatformDisplay;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3fc;

public class DisplayTranslationAccessor implements ValueAccessor<Vector3fc> {
    private final PlatformDisplay entity;

    public DisplayTranslationAccessor(PlatformDisplay entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull Vector3fc getValue() {
        return entity.getTranslation();
    }

    @Override
    public void setValue(@NotNull Vector3fc value) {
        entity.setTranslation(value);
        entity.setInterpolationDelay(0);
    }
}
