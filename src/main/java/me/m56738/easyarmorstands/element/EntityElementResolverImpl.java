package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.EntityElementProvider;
import me.m56738.easyarmorstands.api.element.EntityElementResolver;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Entity;
import me.m56738.easyarmorstands.platform.reference.Reference;
import me.m56738.easyarmorstands.shape.ShapeProviderFactory;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class EntityElementResolverImpl implements EntityElementResolver {
    private final Reference<ShapeProviderFactory> shapeProviderFactory;
    private final EntityElementProviderRegistryImpl entityElementProviderRegistry;

    public EntityElementResolverImpl(Reference<ShapeProviderFactory> shapeProviderFactory, EntityElementProviderRegistryImpl entityElementProviderRegistry) {
        this.shapeProviderFactory = shapeProviderFactory;
        this.entityElementProviderRegistry = entityElementProviderRegistry;
    }

    @Override
    public @Nullable Element resolve(Entity entity) {
        if (!PlatformTypes.internal(entity).isValid()) {
            return null;
        }
        if (shapeProviderFactory.get().isShape(PlatformTypes.internal(entity))) {
            return null;
        }
        return entityElementProviderRegistry.getElement(PlatformTypes.internal(entity));
    }

    @Override
    public void register(Entity entity) {
        if (entityElementProviderRegistry.getReferencedProvider(PlatformTypes.internal(entity)) != null) {
            return;
        }
        EntityElementProvider provider = entityElementProviderRegistry.findProvider(PlatformTypes.internal(entity));
        if (provider != null) {
            register(entity, provider);
        }
    }

    @Override
    public void register(Entity entity, EntityElementProvider provider) {
        EntityElementKeys.setProvider(PlatformTypes.internal(entity), provider.key());
    }

    @Override
    public void unregister(Entity entity) {
        EntityElementKeys.setProvider(PlatformTypes.internal(entity), null);
    }

    @Override
    public boolean isRegistered(Entity entity) {
        return EntityElementKeys.getProvider(PlatformTypes.internal(entity)) != null;
    }
}
