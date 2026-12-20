package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.EntityElementProvider;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.particle.ParticleProviderFactory;
import me.m56738.easyarmorstands.platform.entity.Entity;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class EntityElementResolverImpl implements EntityElementResolver {
    private final ParticleProviderFactory particleProviderFactory;
    private final EntityElementProviderRegistryImpl entityElementProviderRegistry;

    public EntityElementResolverImpl(ParticleProviderFactory particleProviderFactory, EntityElementProviderRegistryImpl entityElementProviderRegistry) {
        this.particleProviderFactory = particleProviderFactory;
        this.entityElementProviderRegistry = entityElementProviderRegistry;
    }

    @Override
    public @Nullable Element resolve(Entity entity) {
        if (!entity.isValid()) {
            return null;
        }
        if (particleProviderFactory.isParticle(entity)) {
            return null;
        }
        return entityElementProviderRegistry.getElement(entity);
    }

    @Override
    public void register(Entity entity) {
        if (entityElementProviderRegistry.getReferencedProvider(entity) != null) {
            return;
        }
        EntityElementProvider provider = entityElementProviderRegistry.findProvider(entity);
        if (provider != null) {
            register(entity, provider);
        }
    }

    @Override
    public void register(Entity entity, EntityElementProvider provider) {
        EntityElementKeys.setProvider(entity, provider.key());
    }

    @Override
    public void unregister(Entity entity) {
        EntityElementKeys.setProvider(entity, null);
    }

    @Override
    public boolean isRegistered(Entity entity) {
        return EntityElementKeys.getProvider(entity) != null;
    }
}
