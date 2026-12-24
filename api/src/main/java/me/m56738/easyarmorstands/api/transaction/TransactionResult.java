package me.m56738.easyarmorstands.api.transaction;

import me.m56738.easyarmorstands.api.element.Element;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

/**
 * What was changed by a committed {@link Transaction}.
 */
@ApiStatus.NonExtendable
public interface TransactionResult {
    /**
     * @return False if all properties already had the requested values, or if all changes were reverted.
     */
    boolean hasChanges();

    /**
     * Describes the changes in the same way as a history entry, with the values in the hover text.
     * Uses the custom description if the transaction was committed with one.
     * If nothing was changed, the description says so.
     */
    Component getDescription();

    /**
     * Returns an element which was spawned by this transaction or one nested inside it.
     *
     * @throws IllegalArgumentException If it was spawned by a different transaction.
     */
    <E extends Element> E getElement(PendingElement<E> pendingElement);
}
