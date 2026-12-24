package me.m56738.easyarmorstands.api.transaction;

import me.m56738.easyarmorstands.api.element.Element;
import org.jetbrains.annotations.ApiStatus;

/**
 * An element which is spawned when the transaction is committed.
 *
 * @see TransactionResult#getElement(PendingElement)
 */
@ApiStatus.NonExtendable
public interface PendingElement<E extends Element> {
}
