package me.m56738.easyarmorstands.property;

import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.property.PendingChange;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.ValueChangeException;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.api.property.type.PropertyTypeDefinition;
import me.m56738.easyarmorstands.element.ElementAccessChecker;
import me.m56738.easyarmorstands.platform.PlatformTypes;
import me.m56738.easyarmorstands.platform.api.entity.Player;

class PermissionCheckedPropertyWrapper<T> implements Property<T> {
    private final Property<T> property;
    private final PropertyTypeDefinition<T> definition;
    private final Element element;
    private final Player player;
    private final ElementAccessChecker accessChecker;

    PermissionCheckedPropertyWrapper(Property<T> property, PropertyTypeDefinition<T> definition, Element element, Player player, ElementAccessChecker accessChecker) {
        this.property = property;
        this.definition = definition;
        this.element = element;
        this.player = player;
        this.accessChecker = accessChecker;
    }

    @Override
    public PropertyType<T> getType() {
        return property.getType();
    }

    @Override
    public T getValue() {
        return property.getValue();
    }

    private void checkAllowed(T value) throws ValueChangeException {
        accessChecker.checkChangeProperty(PlatformTypes.internal(player), element, property, definition, value);
    }

    @Override
    public void setValue(T value) throws ValueChangeException {
        checkAllowed(value);
        property.setValue(value);
    }

    @Override
    public PendingChange prepareChange(T value) throws ValueChangeException {
        checkAllowed(value);
        return property.prepareChange(value);
    }

    @Override
    public boolean canChange() {
        return definition.canChange(player);
    }
}
