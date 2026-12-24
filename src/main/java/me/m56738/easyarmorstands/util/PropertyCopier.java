package me.m56738.easyarmorstands.util;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.type.EntityPropertyTypes;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.transaction.ChangeException;
import me.m56738.easyarmorstands.api.transaction.ChangeWriter;
import me.m56738.easyarmorstands.property.ElementProperty;
import me.m56738.easyarmorstands.property.RootProperty;

/**
 * Copies properties to an element. Properties which it doesn't support are skipped.
 */
public class PropertyCopier {
    private int successCount;
    private int unsupportedCount;

    public int getSuccessCount() {
        return successCount;
    }

    public int getUnsupportedCount() {
        return unsupportedCount;
    }

    public void copyProperties(ChangeWriter writer, PropertyContainer destination, PropertyMap source) {
        for (PropertyType<?> type : source.getTypes()) {
            copyProperty(writer, destination, source, type);
        }
    }

    private <T> void copyProperty(ChangeWriter writer, PropertyContainer destination, PropertyMap source, PropertyType<T> type) {
        Property<T> property = destination.getOrNull(type);
        T value = source.get(type);
        if (property != null && value != null) {
            writer.set(property, value);
            successCount++;
        } else {
            unsupportedCount++;
        }
    }

    /**
     * Applies as many properties as possible to an element which was just spawned.
     */
    public static void initialize(Element element, PropertyMap properties) {
        initialize(element, properties, true);
    }

    /**
     * Applies as many properties as possible to an element before it is added to the world,
     * skipping the location and its child properties.
     */
    public static void initializeBeforeSpawn(Element element, PropertyMap properties) {
        initialize(element, properties, false);
    }

    private static void initialize(Element element, PropertyMap properties, boolean includeLocation) {
        for (PropertyType<?> type : properties.getTypes()) {
            initializeProperty(element, properties, type, includeLocation);
        }
    }

    private static <T> void initializeProperty(Element element, PropertyMap properties, PropertyType<T> type, boolean includeLocation) {
        T value = properties.get(type);
        if (value != null && element.getProperties().getOrNull(type) instanceof ElementProperty<?, T> property) {
            if (!includeLocation && property.root().tree().type() == EntityPropertyTypes.LOCATION) {
                return;
            }
            setValueIfPossible(property, value);
        }
    }

    private static <R, T> void setValueIfPossible(ElementProperty<R, T> property, T value) {
        RootProperty<R> root = property.root();
        R rootValue = root.getValue();
        if (value.equals(property.extract(rootValue))) {
            return;
        }
        try {
            root.setValue(property.replace(rootValue, value));
        } catch (ChangeException ignored) {
            // Continue with the other properties
        }
    }
}
