package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

/**
 * Registry for {@link EntityElementProvider entity element providers}.
 *
 * @see EasyArmorStands#getEntityElementProviderRegistry()
 */
public interface EntityElementProviderRegistry {
    /**
     * @throws IllegalArgumentException If a provider with the same key is already registered.
     */
    void register(EntityElementProvider provider);

    void unregister(EntityElementProvider provider);

    @Nullable EntityElementProvider getOrNull(Key key);

    default EntityElementProvider get(Key key) {
        EntityElementProvider provider = getOrNull(key);
        if (provider == null) {
            throw new UnknownEntityElementProviderException(key);
        }
        return provider;
    }
}
