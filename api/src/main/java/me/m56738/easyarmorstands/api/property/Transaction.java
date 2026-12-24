package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * A set of property changes made by a player, which are undone and redone together.
 * <p>
 * Changes are performed immediately, but they are only added to the history when the transaction is committed.
 * Closing the transaction reverts all changes which were not committed:
 * <pre>{@code
 * try (Transaction transaction = eas.getTransactionFactory().begin(player)) {
 *     transaction.set(property, value);
 *     transaction.commit();
 * }
 * }</pre>
 * Only the code which began a transaction should commit, revert or close it.
 * Pass it to other code as a {@link PropertyWriter}.
 *
 * @see EasyArmorStands#getTransactionFactory()
 */
@ApiStatus.NonExtendable
public interface Transaction extends PropertyWriter, AutoCloseable {
    /**
     * Sets the description of the history entry, or {@code null} to describe the individual changes.
     * <p>
     * It is only used if multiple properties were changed. A single change is always described by its old and new value.
     * A nested transaction passes its description to the outer transaction when it is committed.
     */
    void setDescription(@Nullable Component description);

    /**
     * Adds the changes to the history as a single entry, or to the outer transaction if this one is nested.
     * Does nothing if nothing was changed.
     * <p>
     * The transaction is empty afterwards and can be used for further changes.
     */
    void commit();

    /**
     * Restores the original values of all properties which were changed since the last commit, without permission checks.
     * <p>
     * If a value can't be restored, the remaining ones are still restored. The change which couldn't be reverted
     * remains part of the transaction.
     *
     * @throws ValueChangeException If at least one value could not be restored.
     */
    void revert() throws ValueChangeException;

    /**
     * Reverts all changes which were not committed.
     * <p>
     * Changes which can't be reverted are committed instead, so that the player can still undo them.
     */
    @Override
    void close();
}
