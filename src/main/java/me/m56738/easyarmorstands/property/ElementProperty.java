package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;

public record ElementProperty<T>(Element element, PropertyType<T> type, PropertyTypeDefinition<T> definition,
                                 ValueAccessor<T> accessor) implements Property<T> {
    @Override
    public PropertyType<T> getType() {
        return type;
    }

    @Override
    public PropertyTypeDefinition<T> getDefinition() {
        return definition;
    }

    @Override
    public T getValue() {
        return accessor.getValue();
    }

    /**
     * Changes the value without permission checks or history tracking.
     */
    public void setValue(T value) throws ValueChangeException {
        accessor.setValue(value);
    }
}
