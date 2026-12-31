package me.m56738.easyarmorstands.paper.shape;

import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.paper.entity.PaperEntity;
import me.m56738.easyarmorstands.platform.paper.entity.PaperPlayer;
import me.m56738.easyarmorstands.shape.GizmoShapeProvider;
import me.m56738.easyarmorstands.shape.ShapeProviderFactory;
import me.m56738.gizmo.api.GizmoInterpolation;
import me.m56738.gizmo.paper.api.PaperGizmos;

public class PaperGizmoShapeProviderFactory implements ShapeProviderFactory {
    private final PaperGizmos gizmos;

    public PaperGizmoShapeProviderFactory(PaperGizmos gizmos) {
        this.gizmos = gizmos;
    }

    @Override
    public GizmoShapeProvider createShapeProvider(PlatformPlayer player) {
        return new GizmoShapeProvider(gizmos.player(PaperPlayer.toNative(player)));
    }

    @Override
    public boolean isShape(PlatformEntity entity) {
        return PaperEntity.toNative(entity).hasMetadata("gizmo");
    }

    @Override
    public GizmoInterpolation getInterpolation(PlatformEntity entity) {
        return PaperGizmos.getInterpolation(PaperEntity.toNative(entity));
    }
}
