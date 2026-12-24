package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.PropertyWriter;
import me.m56738.easyarmorstands.api.property.ValueChangeException;

@FunctionalInterface
public interface PropertyChange {
    void apply(PropertyWriter writer) throws ValueChangeException;
}
