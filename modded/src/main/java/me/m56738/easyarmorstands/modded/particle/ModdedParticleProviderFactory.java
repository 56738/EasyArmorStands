package me.m56738.easyarmorstands.modded.particle;

import me.m56738.easyarmorstands.api.particle.ParticleProvider;
import me.m56738.easyarmorstands.particle.GizmoParticleProvider;
import me.m56738.easyarmorstands.particle.ParticleProviderFactory;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedEntity;
import me.m56738.easyarmorstands.platform.modded.entity.ModdedPlayer;
import me.m56738.gizmo.modded.api.ModdedServerGizmos;

public class ModdedParticleProviderFactory implements ParticleProviderFactory {
    private final ModdedServerGizmos gizmos;

    public ModdedParticleProviderFactory(ModdedServerGizmos gizmos) {
        this.gizmos = gizmos;
    }

    @Override
    public ParticleProvider createParticleProvider(PlatformPlayer player) {
        return new GizmoParticleProvider(gizmos.player(ModdedPlayer.toNative(player)));
    }

    @Override
    public boolean isParticle(PlatformEntity entity) {
        return gizmos.isGizmo(ModdedEntity.toNative(entity));
    }
}
