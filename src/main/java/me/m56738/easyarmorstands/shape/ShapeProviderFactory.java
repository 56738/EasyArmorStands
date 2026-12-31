package me.m56738.easyarmorstands.shape;

import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.gizmo.api.GizmoInterpolation;

public interface ShapeProviderFactory {
    GizmoShapeProvider createShapeProvider(PlatformPlayer player);

    boolean isShape(PlatformEntity entity);

    /**
     * Returns the interpolation which matches the movement of the entity on the client.
     */
    GizmoInterpolation getInterpolation(PlatformEntity entity);
}
