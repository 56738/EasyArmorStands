package me.m56738.easyarmorstands.property.entity;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.platform.entity.PlatformLivingEntity;
import org.jetbrains.annotations.NotNull;

public class EntityScaleAccessor implements ValueAccessor<Double> {
    private final PlatformLivingEntity entity;

    public EntityScaleAccessor(PlatformLivingEntity entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull Double getValue() {
        return entity.getScaleAttribute();
    }

    @Override
    public void setValue(@NotNull Double value) {
        entity.setScaleAttribute(value);
    }
}
