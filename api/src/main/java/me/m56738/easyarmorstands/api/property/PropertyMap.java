package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * A mutable map of property values which are not attached to an element.
 */
public final class PropertyMap {
    private final Map<PropertyType<?>, Object> values = new TreeMap<>(Comparator.comparing(PropertyType::key));

    public PropertyMap() {
    }

    /**
     * Copies the current values of the properties.
     */
    public PropertyMap(PropertyContainer properties) {
        properties.forEach(this::putProperty);
    }

    private <T> void putProperty(Property<T> property) {
        put(property.getType(), property.getValue());
    }

    @SuppressWarnings("unchecked")
    public <T> @Nullable T get(PropertyType<T> type) {
        return (T) values.get(type);
    }

    public <T> void put(PropertyType<T> type, T value) {
        values.put(type, Objects.requireNonNull(value));
    }

    public void putAll(PropertyMap properties) {
        values.putAll(properties.values);
    }

    public void remove(PropertyType<?> type) {
        values.remove(type);
    }

    /**
     * Returns an unmodifiable view of the types which have a value.
     */
    public Set<PropertyType<?>> getTypes() {
        return Collections.unmodifiableSet(values.keySet());
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    public void clear() {
        values.clear();
    }

    @Override
    public String toString() {
        return values.toString();
    }
}
