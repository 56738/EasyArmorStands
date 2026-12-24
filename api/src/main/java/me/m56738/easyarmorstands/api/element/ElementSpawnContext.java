package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * Provided to {@link ElementType#spawn} by a transaction, which takes care of permission checks and history tracking.
 *
 * @see ChangeWriter#spawn(ElementType, PropertyMap)
 */
@ApiStatus.NonExtendable
public interface ElementSpawnContext {
    /**
     * Returns the player who is spawning the element, or {@code null} if the transaction doesn't belong to a player.
     */
    @Nullable Player getPlayer();

    /**
     * Returns the properties which should be applied to the element.
     */
    PropertyMap getProperties();
}
