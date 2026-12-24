package me.m56738.easyarmorstands.api.transaction;

import me.m56738.easyarmorstands.api.EasyArmorStands;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * A set of changes made by a player, which are undone and redone together.
 * <p>
 * The changes are performed when the transaction is committed. Closing it without committing it discards them:
 * <pre>{@code
 * try (Transaction transaction = eas.getTransactionFactory().begin(player)) {
 *     transaction.set(property, value);
 *     transaction.commit();
 * }
 * }</pre>
 * Only the code which began a transaction should commit, revert or close it.
 * Pass it to other code as a {@link ChangeWriter}.
 *
 * @see EasyArmorStands#getTransactionFactory()
 */
@ApiStatus.NonExtendable
public interface Transaction extends ChangeWriter, AutoCloseable {
    /**
     * Performs the changes if the player is allowed to, and adds them to the history as a single entry, or to the outer
     * transaction if this one is nested.
     * <p>
     * Everything is checked before anything is changed. If the commit fails, the transaction is reverted like
     * {@link #revert()} and remains open.
     * <p>
     * A transaction can only be committed once, and can't be used for further changes afterwards.
     *
     * @return The changes made by this transaction. If it is nested, those of the outer transaction are not included.
     * @throws ChangeException If a change could not be performed, for example because the player is not allowed to.
     * @throws IllegalStateException If the transaction was already committed or closed.
     */
    default TransactionResult commit() throws ChangeException {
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
     * @param description The description, or {@code null} to generate one from the changes.
     * @return The changes made by this transaction. If it is nested, those of the outer transaction are not included.
     * @throws ChangeException If a change could not be performed, for example because the player is not allowed to.
     * @throws IllegalStateException If the transaction was already committed or closed.
     */
    TransactionResult commit(@Nullable Component description) throws ChangeException;

    /**
     * Discards the changes which were not performed yet, and reverts those of nested transactions without permission
     * checks.
     * The transaction can still be used for further changes.
     * <p>
     * If an element can't be reverted, the other ones are still reverted. The changes of the element which couldn't be
     * reverted remain part of the transaction.
     *
     * @throws ChangeException       If at least one change could not be reverted.
     * @throws IllegalStateException If the transaction was already committed or closed.
     */
    void revert() throws ChangeException;

    /**
     * Reverts the transaction like {@link #revert()} if it was not committed.
     * <p>
     * Changes which can't be reverted are committed instead, so that the player can still undo them.
     */
    @Override
    void close();
}
