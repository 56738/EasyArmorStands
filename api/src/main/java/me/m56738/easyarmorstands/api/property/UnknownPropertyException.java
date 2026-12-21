package me.m56738.easyarmorstands.api.property;

import me.m56738.easyarmorstands.api.property.type.PropertyType;

public class UnknownPropertyException extends RuntimeException {
    private final PropertyType<?> type;

    public UnknownPropertyException(PropertyType<?> type) {
        super(type.key().asString());
        this.type = type;
    }

    public PropertyType<?> getType() {
        return type;
    }
}
