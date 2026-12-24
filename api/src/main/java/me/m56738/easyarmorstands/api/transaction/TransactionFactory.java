package me.m56738.easyarmorstands.api.transaction;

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
     * @throws ChangeException If the change could not be performed.
     */
    default TransactionResult perform(Player player, Change change) throws ChangeException {
        return perform(player, change, null);
    }

    /**
     * Performs a change like {@link #perform(Player, Change)}, with a custom description for the history entry.
     *
     * @param description The description, or {@code null} to generate one from the changes.
     * @throws ChangeException If the change could not be performed.
     * @see Transaction#commit(Component)
     */
    TransactionResult perform(Player player, Change change, @Nullable Component description) throws ChangeException;

    /**
     * Performs a change as a single transaction and tells the player what was changed, or why it failed.
     * If it fails, everything is reverted.
     *
     * @param player The player who is making the changes. Used for permission checks and to store the history.
     * @return Whether anything was changed. False if the change failed.
     */
    default boolean performWithFeedback(Player player, Change change) {
        return performWithFeedback(player, change, null);
    }

    /**
     * Performs a change like {@link #performWithFeedback(Player, Change)}, with a custom description for the
     * history entry and the message.
     *
     * @param description The description, or {@code null} to generate one from the changes.
     * @return Whether anything was changed. False if the change failed.
     * @see Transaction#commit(Component)
     */
    boolean performWithFeedback(Player player, Change change, @Nullable Component description);

    /**
     * Starts a transaction which is not associated with a player, for example to configure an element while spawning it.
     * <p>
     * There are no permission checks and no events, and committed changes are not added to any history.
     */
    Transaction beginUnchecked();
}
