package me.m56738.easyarmorstands.api.element;

import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * Provided to {@link Element#destroy} by a transaction, which takes care of permission checks and history tracking.
 *
 * @see ChangeWriter#destroy(Element)
 */
@ApiStatus.NonExtendable
public interface ElementDestroyContext {
    /**
     * Returns the player who is destroying the element, or {@code null} if the transaction doesn't belong to a player.
     */
    @Nullable Player getPlayer();
}
