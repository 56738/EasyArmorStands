package me.m56738.easyarmorstands.history;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.type.PropertyType;

public record ChangeKey<T>(Element element, PropertyType<T> propertyType) {
}
