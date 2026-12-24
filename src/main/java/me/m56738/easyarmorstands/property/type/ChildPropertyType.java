package me.m56738.easyarmorstands.property.type;

import me.m56738.easyarmorstands.api.property.type.PropertyType;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Describes how the value of a property is contained in the value of its parent property.
 */
public record ChildPropertyType<P, C>(PropertyType<C> type, Function<P, C> getter, BiFunction<P, C, P> setter) {
}
