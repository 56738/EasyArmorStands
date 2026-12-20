package me.m56738.easyarmorstands.paper.shape;

import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.paper.entity.PaperEntity;
import me.m56738.easyarmorstands.platform.paper.entity.PaperPlayer;
import me.m56738.easyarmorstands.shape.GizmoShapeProvider;
import me.m56738.easyarmorstands.shape.ShapeProviderFactory;
import me.m56738.gizmo.bukkit.api.BukkitGizmos;

public class PaperGizmoShapeProviderFactory implements ShapeProviderFactory {
    private final BukkitGizmos gizmos;

    public PaperGizmoShapeProviderFactory(BukkitGizmos gizmos) {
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
}
