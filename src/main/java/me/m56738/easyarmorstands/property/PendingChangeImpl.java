package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueChangeException;

public class PendingChangeImpl<T> implements PendingChange {
    private final Property<T> property;
    private final T value;

    public PendingChangeImpl(Property<T> property, T value) {
        this.property = property;
        this.value = value;
    }

    @Override
    public void execute() throws ValueChangeException {
        property.setValue(value);
    }
}
