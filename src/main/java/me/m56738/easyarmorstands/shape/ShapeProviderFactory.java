package me.m56738.easyarmorstands.shape;

import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public interface ShapeProviderFactory {
    GizmoShapeProvider createShapeProvider(PlatformPlayer player);

    boolean isShape(PlatformEntity entity);
}
