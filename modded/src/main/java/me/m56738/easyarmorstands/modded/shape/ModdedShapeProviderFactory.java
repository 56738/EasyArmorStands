package me.m56738.easyarmorstands.modded.shape;

import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedEntity;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedPlayer;
import me.m56738.easyarmorstands.shape.GizmoShapeProvider;
import me.m56738.easyarmorstands.shape.ShapeProviderFactory;
import me.m56738.gizmo.api.GizmoInterpolation;
import me.m56738.gizmo.modded.api.ModdedServerGizmos;

public class ModdedShapeProviderFactory implements ShapeProviderFactory {
    private final ModdedServerGizmos gizmos;

    public ModdedShapeProviderFactory(ModdedServerGizmos gizmos) {
        this.gizmos = gizmos;
    }

    @Override
    public GizmoShapeProvider createShapeProvider(PlatformPlayer player) {
        return new GizmoShapeProvider(gizmos.player(ModdedPlayer.toNative(player)));
    }

    @Override
    public boolean isShape(PlatformEntity entity) {
        return gizmos.isGizmo(ModdedEntity.toNative(entity));
    }

    @Override
    public GizmoInterpolation getInterpolation(PlatformEntity entity) {
        return ModdedServerGizmos.getInterpolation(ModdedEntity.toNative(entity));
    }
}
