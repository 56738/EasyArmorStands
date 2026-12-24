package me.m56738.easyarmorstands.api.property;

import org.jetbrains.annotations.ApiStatus;

import java.util.function.Consumer;

/**
 * Changes properties as part of a {@link Transaction} which is controlled by someone else.
 * <p>
 * Whoever provided the writer decides whether the changes are committed or reverted.
 */
@ApiStatus.NonExtendable
public interface PropertyWriter {
    /**
     * Changes the value of a property, if the player is allowed to.
     * <p>
     * If the property belongs to multiple elements, either all of them are changed or none.
     *
     * @throws ValueChangeException     If the value could not be changed, for example because the player is not allowed to.
     * @throws IllegalArgumentException If the property does not belong to an element.
     * @throws IllegalStateException    If the transaction was already committed or closed.
     */
    <T> void set(Property<T> property, T value) throws ValueChangeException;

    /**
     * Changes multiple properties at once, if the player is allowed to. Either all of them are changed or none.
     * <p>
     * Properties which are children of the same property are changed in a single step. For example, changing the
     * position and yaw of an entity only teleports it once.
     * <p>
     * The changes are performed after the consumer returns, reading a property inside it returns the old value.
     *
     * @throws ValueChangeException     If a value could not be changed, for example because the player is not allowed to.
     * @throws IllegalArgumentException If a property does not belong to an element.
     * @throws IllegalStateException    If the transaction was already committed or closed.
     */
    void batch(Consumer<PropertyBatch> changes) throws ValueChangeException;

    /**
     * Begins a nested transaction, for changes which should only be performed together.
     * <p>
     * Committing it adds its changes to the outer transaction, without adding them to the history.
     * Reverting or closing it only affects its own changes, and restores the values from before it began:
     * <pre>{@code
     * try (Transaction step = writer.begin()) {
     *     step.set(firstProperty, firstValue);
     *     step.set(secondProperty, secondValue);
     *     step.commit();
     * }
     * }</pre>
     * This writer must not be used until the nested transaction is closed.
     *
     * @throws IllegalStateException If the transaction was already committed or closed.
     */
    Transaction begin();
}
