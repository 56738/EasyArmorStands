package me.m56738.easyarmorstands.property.entity;

import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.platform.api.util.Location;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3dc;

public class EntityLocationAccessor implements ValueAccessor<Location> {
    private static final double HEIGHT_LIMIT = 20000000;
    private static final double COORDINATE_LIMIT = 30000000;
    private final PlatformEntity entity;

    public EntityLocationAccessor(PlatformEntity entity) {
        this.entity = entity;
    }

    @Override
    public @NotNull Location getValue() {
        return entity.location();
    }

    @Override
    public void setValue(@NotNull Location value) throws ValueChangeException {
        if (!isValid(value)) {
            throw new ValueChangeException(Component.translatable("easyarmorstands.error.outside-world"));
        }
        if (!entity.teleport(value)) {
            throw new ValueChangeException(Component.translatable("easyarmorstands.error.cannot-move"));
        }
        entity.setFallDistance(0);
    }

    private boolean isValid(@NotNull Location location) {
        Vector3dc position = location.position();
        return isValid(position.x(), COORDINATE_LIMIT) &&
                isValid(position.y(), HEIGHT_LIMIT) &&
                isValid(position.z(), COORDINATE_LIMIT);
    }

    private boolean isValid(double value, double limit) {
        return isValid(value, -limit, limit);
    }

    private boolean isValid(double value, double min, double max) {
        return value >= min && value < max;
    }
}
