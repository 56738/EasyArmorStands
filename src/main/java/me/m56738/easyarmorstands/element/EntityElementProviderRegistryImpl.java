package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.EntityElementProvider;
import me.m56738.easyarmorstands.api.element.EntityElementProvider.Priority;
import me.m56738.easyarmorstands.api.element.EntityElementProviderRegistry;
import me.m56738.easyarmorstands.platform.entity.PlatformEntity;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EntityElementProviderRegistryImpl implements EntityElementProviderRegistry {
    private final Map<Key, EntityElementProvider> providers = new HashMap<>();
    private final Map<Priority, List<EntityElementProvider>> providersByPriority = new LinkedHashMap<>();

    public EntityElementProviderRegistryImpl() {
        for (Priority priority : Priority.values()) {
            providersByPriority.put(priority, new ArrayList<>());
        }
    }

    @Override
    public void register(EntityElementProvider provider) {
        if (providers.putIfAbsent(provider.key(), provider) != null) {
            throw new IllegalArgumentException("Entity element provider already registered: " + provider.key().asString());
        }
        providersByPriority.get(provider.getPriority()).add(provider);
    }

    @Override
    public void unregister(EntityElementProvider provider) {
        if (providers.remove(provider.key(), provider)) {
            providersByPriority.get(provider.getPriority()).remove(provider);
        }
    }

    @Override
    public @Nullable EntityElementProvider getOrNull(Key key) {
        return providers.get(key);
    }

    public @Nullable Element getElement(PlatformEntity entity) {
        Element element = getElementFromReferencedProvider(entity);
        if (element != null) {
            return element;
        }
        for (List<EntityElementProvider> providers : providersByPriority.values()) {
            for (EntityElementProvider provider : providers) {
                if (provider.canDetect(entity)) {
                    element = provider.getElement(entity);
                    if (element != null) {
                        return element;
                    }
                }
            }
        }
        return null;
    }

    public @Nullable EntityElementProvider findProvider(PlatformEntity entity) {
        for (List<EntityElementProvider> providers : providersByPriority.values()) {
            for (EntityElementProvider provider : providers) {
                if (provider.getElement(entity) != null) {
                    return provider;
                }
            }
        }
        return null;
    }

    private @Nullable Element getElementFromReferencedProvider(PlatformEntity entity) {
        EntityElementProvider provider = getReferencedProvider(entity);
        if (provider == null) {
            return null;
        }
        return provider.getElement(entity);
    }

    public @Nullable EntityElementProvider getReferencedProvider(PlatformEntity entity) {
        Key providerKey = EntityElementKeys.getProvider(entity);
        if (providerKey == null) {
            return null;
        }
        return providers.get(providerKey);
    }
}
