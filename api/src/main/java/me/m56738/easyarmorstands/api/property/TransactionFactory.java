package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.platform.api.entity.Player;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@ApiStatus.NonExtendable
public interface TransactionFactory {
    /**
     * Starts a transaction.
     *
     * @param player The player who is making the changes. Used for permission checks and to store the history.
     */
    Transaction begin(Player player);

    /**
     * Performs a change as a single transaction. If it fails, everything is reverted.
     *
     * @param player The player who is making the changes. Used for permission checks and to store the history.
     * @throws ValueChangeException If the change threw it.
     */
    default TransactionResult perform(Player player, PropertyChange change) throws ValueChangeException {
        return perform(player, change, null);
    }

    /**
     * Performs a change like {@link #perform(Player, PropertyChange)}, with a custom description for the history entry.
     *
     * @param description The description, or {@code null} to list the changed properties.
     * @throws ValueChangeException If the change threw it.
     * @see Transaction#commit(Component)
     */
    TransactionResult perform(Player player, PropertyChange change, @Nullable Component description) throws ValueChangeException;

    /**
     * Performs a change as a single transaction and tells the player what was changed, or why it failed.
     * If it fails, everything is reverted.
     *
     * @param player The player who is making the changes. Used for permission checks and to store the history.
     * @return Whether anything was changed. False if the change failed.
     */
    default boolean performWithFeedback(Player player, PropertyChange change) {
        return performWithFeedback(player, change, null);
    }

    /**
     * Performs a change like {@link #performWithFeedback(Player, PropertyChange)}, with a custom description for the
     * history entry and the message.
     *
     * @param description The description, or {@code null} to list the changed properties.
     * @return Whether anything was changed. False if the change failed.
     * @see Transaction#commit(Component)
     */
    boolean performWithFeedback(Player player, PropertyChange change, @Nullable Component description);

    /**
     * Starts a transaction which is not associated with a player, for example to configure an element while spawning it.
     * <p>
     * There are no permission checks and no events, and committed changes are not added to any history.
     */
    Transaction beginUnchecked();
}
