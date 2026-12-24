package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface Property<T> {
    /**
     * Returns the type of this property.
     *
     * @return The type.
     */
    PropertyType<T> getType();

    /**
     * Returns the definition which was registered for the type of this property.
     */
    PropertyTypeDefinition<T> getDefinition();

    /**
     * Returns the current value of this property.
     *
     * @return The current value.
     */
    T getValue();

    /**
     * Changes the value of this property.
     *
     * @param value The new value.
     * @throws ValueChangeException If the value could not be changed, for example because the player is not allowed to.
     */
    void setValue(T value) throws ValueChangeException;

    /**
     * Prepares a change which will be performed later.
     * <p>
     * This checks whether the change is allowed, which makes it possible to perform several changes only if all of them are allowed.
     * {@link PendingChange#execute() Executing} the change may still fail.
     *
     * @param value The new value.
     * @return The pending change.
     * @throws ValueChangeException If the change is not allowed.
     */
    PendingChange prepareChange(T value) throws ValueChangeException;

    /**
     * Returns whether this property can be changed.
     * If this property was obtained for a player, this checks whether that player is allowed to change it.
     * <p>
     * Changing the value may still fail, for example because the new value is not allowed.
     */
    boolean canChange();
}
