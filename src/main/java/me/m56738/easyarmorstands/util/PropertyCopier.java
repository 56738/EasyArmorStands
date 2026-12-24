package me.m56738.easyarmorstands.util;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.PropertyMap;
import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;

public class PropertyCopier {
    private int successCount;
    private int failureCount;

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public void copyProperties(PropertyWriter writer, PropertyContainer destination, PropertyMap source) {
        for (PropertyType<?> type : source.getTypes()) {
            try {
                if (copyProperty(writer, destination, source, type)) {
                    successCount++;
                } else {
                    failureCount++;
                }
            } catch (ValueChangeException e) {
                failureCount++;
            }
        }
    }

    private <T> boolean copyProperty(PropertyWriter writer, PropertyContainer destination, PropertyMap source, PropertyType<T> type) throws ValueChangeException {
        Property<T> property = destination.getOrNull(type);
        T value = source.get(type);
        if (property != null && value != null) {
            writer.set(property, value);
            return true;
        }
        return false;
    }
}
