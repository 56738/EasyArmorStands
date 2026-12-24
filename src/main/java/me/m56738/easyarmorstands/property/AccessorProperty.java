package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueAccessor;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;

record AccessorProperty<T>(PropertyType<T> type, PropertyTypeDefinition<T> definition, ValueAccessor<T> accessor) implements Property<T> {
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

    @Override
    public void setValue(T value) throws ValueChangeException {
        accessor.setValue(value);
    }

    @Override
    public PendingChange prepareChange(T value) {
        return new PendingChangeImpl<>(this, value);
    }

    @Override
    public boolean canChange() {
        return true;
    }
}
