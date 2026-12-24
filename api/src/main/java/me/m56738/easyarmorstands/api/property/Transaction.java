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
     * Adds the changes to the history as a single entry, or to the outer transaction if this one is nested.
     * Does nothing if nothing was changed.
     * <p>
     * A transaction can only be committed once, and can't be used for further changes afterwards.
     *
     * @return The changes made by this transaction. If it is nested, those of the outer transaction are not included.
     * @throws IllegalStateException If the transaction was already committed or closed.
     */
    default TransactionResult commit() {
        return commit(null);
    }

    /**
     * Commits the changes like {@link #commit()}, with a custom description for the history entry and the result.
     * <p>
     * Useful if the changed properties don't make it obvious what the player did.
     * The number of elements and the changed values are added automatically.
     * <p>
     * If this transaction is nested, the description is only used for its own result. The outer transaction creates the
     * history entry and has its own description.
     *
     * @param description The description, or {@code null} to list the changed properties.
     * @return The changes made by this transaction. If it is nested, those of the outer transaction are not included.
     * @throws IllegalStateException If the transaction was already committed or closed.
     */
    TransactionResult commit(@Nullable Component description);

    /**
     * Restores the original values of all properties which were changed, without permission checks.
     * The transaction can still be used for further changes.
     * <p>
     * If a value can't be restored, the remaining ones are still restored. The change which couldn't be reverted
     * remains part of the transaction.
     *
     * @throws ValueChangeException  If at least one value could not be restored.
     * @throws IllegalStateException If the transaction was already committed or closed.
     */
    void revert() throws ValueChangeException;

    /**
     * Reverts all changes if the transaction was not committed.
     * <p>
     * Changes which can't be reverted are committed instead, so that the player can still undo them.
     */
    @Override
    void close();
}
