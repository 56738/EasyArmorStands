package me.m56738.easyarmorstands.util;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.ValueChangeException;

public class PropertyCopier {
    private int successCount;
    private int failureCount;

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public void copyProperties(PropertyContainer destination, PropertyContainer source) {
        source.forEach(p -> {
            try {
                if (copyProperty(destination, p)) {
                    successCount++;
                } else {
                    failureCount++;
                }
            } catch (ValueChangeException e) {
                failureCount++;
            }
        });
    }

    private <T> boolean copyProperty(PropertyContainer destination, Property<T> source) throws ValueChangeException {
        Property<T> property = destination.getOrNull(source.getType());
        if (property != null) {
            property.setValue(source.getValue());
            return true;
        }
        return false;
    }
}
