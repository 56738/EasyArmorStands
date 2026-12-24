package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;

public class ImmutablePropertyContainer extends PropertyWrapperContainer {
    private ImmutablePropertyContainer(PropertyContainer container) {
        super(container);
    }

    public static PropertyContainer of(PropertyContainer container) {
        if (container instanceof ImmutablePropertyContainer) {
            return container;
        }
        return new ImmutablePropertyContainer(container);
    }

    @Override
    protected <T> Property<T> wrap(Property<T> property) {
        return new ImmutableProperty<>(property.getType(), property.getDefinition(), property.getValue());
    }
}
