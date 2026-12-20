package me.m56738.easyarmorstands.particle;

import me.m56738.easyarmorstands.api.particle.ParticleProvider;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;

public interface ParticleProviderFactory {
    ParticleProvider createParticleProvider(PlatformPlayer player);

    boolean isParticle(PlatformEntity entity);
}
