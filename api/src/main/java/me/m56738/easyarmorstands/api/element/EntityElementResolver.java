package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.platform.api.entity.Entity;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface EntityElementResolver {
    /**
     * Attempts to resolve the entity into an element.
     *
     * @param entity the entity to resolve
     * @return the element or {@code null}
     */
    @Nullable Element resolve(Entity entity);

    /**
     * Finds a provider which can create an element for the entity and {@link #register(Entity, EntityElementProvider) stores it inside the entity}.
     * <p>
     * Does nothing if the entity already references a provider.
     *
     * @param entity the entity
     */
    void register(Entity entity);

    /**
     * Stores the key of the entity element provider inside the entity.
     * <p>
     * The provider will automatically be used when {@link #resolve resolving the entity into an element}.
     *
     * @param entity   the entity
     * @param provider the provider
     */
    void register(Entity entity, EntityElementProvider provider);

    /**
     * Removes the stored provider from the entity.
     *
     * @param entity the entity
     */
    void unregister(Entity entity);

    /**
     * Returns whether the entity stores an entity element provider.
     *
     * @param entity the entity
     * @return whether a provider is stored
     */
    boolean isRegistered(Entity entity);
}
