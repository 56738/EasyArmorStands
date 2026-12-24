package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.PropertyType;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public record PropertyChanges(Map<PropertyType<?>, PropertyChange<?>> changes) {
    public static PropertyChanges of(PropertyChange<?> change) {
        return new PropertyChanges(Map.of(change.type(), change));
    }

    public Collection<PropertyChange<?>> values() {
        return changes.values();
    }

    public boolean isEmpty() {
        return changes.isEmpty();
    }

    public PropertyChanges merge(PropertyChanges next) {
        Map<PropertyType<?>, PropertyChange<?>> combined = new LinkedHashMap<>(changes);
        next.changes.forEach((type, change) -> combined.merge(type, change, PropertyChange::merge));
        combined.values().removeIf(change -> !change.isEffective());
        return new PropertyChanges(combined);
    }

    public PropertyChanges reverse() {
        Map<PropertyType<?>, PropertyChange<?>> reversed = new LinkedHashMap<>(changes);
        reversed.replaceAll((_, change) -> change.reverse());
        return new PropertyChanges(reversed);
    }

    void applyTo(PropertyMap properties) {
        for (PropertyChange<?> change : changes.values()) {
            applyTo(properties, change);
        }
    }

    private static <R> void applyTo(PropertyMap properties, PropertyChange<R> change) {
        R current = properties.get(change.type());
        properties.put(change.type(), current != null ? change.applyTo(current) : change.value());
    }
}
