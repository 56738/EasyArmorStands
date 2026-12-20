package me.m56738.easyarmorstands.api.property.type;

import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

/**
 * Formats property values.
 * Uses the property type's formatter if it has one, otherwise formats the value itself.
 */
@NullMarked
public interface PropertyFormatter {
    <T> Component format(PropertyType<T> type, T value);

    <T> String formatAsString(PropertyType<T> type, T value);
}
