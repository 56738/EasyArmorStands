package me.m56738.easyarmorstands.api.transaction;

/**
 * A change which may consist of any number of steps.
 * <p>
 * The steps are performed after {@link #apply} returns and may still fail. Anything which depends on their success
 * has to happen after {@link TransactionFactory#perform}.
 *
 * @see TransactionFactory#perform
 */
@FunctionalInterface
public interface Change {
    void apply(ChangeWriter writer) throws ChangeException;
}
