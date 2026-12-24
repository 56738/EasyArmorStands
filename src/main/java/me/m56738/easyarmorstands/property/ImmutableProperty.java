package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.message.Message;

import java.util.Objects;

class ImmutableProperty<T> implements Property<T> {
    private final PropertyType<T> type;
    private final PropertyTypeDefinition<T> definition;
    private final T value;

    ImmutableProperty(PropertyType<T> type, PropertyTypeDefinition<T> definition, T value) {
        this.type = Objects.requireNonNull(type);
        this.definition = Objects.requireNonNull(definition);
        this.value = Objects.requireNonNull(value);
    }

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
        return value;
    }

    @Override
    public void setValue(T value) throws ValueChangeException {
        throw new ValueChangeException(Message.component("easyarmorstands.error.cannot-change"));
    }

    @Override
    public PendingChange prepareChange(T value) throws ValueChangeException {
        throw new ValueChangeException(Message.component("easyarmorstands.error.cannot-change"));
    }

    @Override
    public boolean canChange() {
        return false;
    }
}
