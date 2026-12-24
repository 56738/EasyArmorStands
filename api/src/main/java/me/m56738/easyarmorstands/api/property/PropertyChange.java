package me.m56738.easyarmorstands.api.property;

/**
 * A change which consists of any number of property changes.
 *
 * @see TransactionFactory#perform
 */
@FunctionalInterface
public interface PropertyChange {
    void apply(PropertyWriter writer) throws ValueChangeException;
}
