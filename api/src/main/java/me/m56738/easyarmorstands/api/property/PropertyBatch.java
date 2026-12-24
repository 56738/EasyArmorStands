package me.m56738.easyarmorstands.api.property;

import org.jetbrains.annotations.ApiStatus;

/**
 * Collects changes which are performed together.
 *
 * @see PropertyWriter#batch
 */
@ApiStatus.NonExtendable
public interface PropertyBatch {
    /**
     * Adds a change. If it overlaps with a previous change, the last one wins.
     *
     * @throws IllegalArgumentException If the property does not belong to an element.
     */
    <T> void set(Property<T> property, T value);
}
