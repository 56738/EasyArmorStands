package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.platform.api.entity.Player;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface TransactionFactory {
    /**
     * Starts a transaction.
     *
     * @param player The player who is making the changes. Used for permission checks and to store the history.
     */
    Transaction begin(Player player);

    /**
     * Starts a transaction which is not associated with a player, for example to configure an element while spawning it.
     * <p>
     * There are no permission checks and no events, and committed changes are not added to any history.
     */
    Transaction beginUnchecked();
}
