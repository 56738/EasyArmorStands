package me.m56738.easyarmorstands.element;

import me.m56738.easyarmorstands.api.element.DestroyableElement;
import me.m56738.easyarmorstands.api.element.EditableElement;
import me.m56738.easyarmorstands.api.element.Element;
import me.m56738.easyarmorstands.api.element.ElementType;
import me.m56738.easyarmorstands.api.property.Property;
import me.m56738.easyarmorstands.api.property.PropertyContainer;
import me.m56738.easyarmorstands.api.property.type.PropertyType;
import me.m56738.easyarmorstands.event.EventDispatcher;
import me.m56738.easyarmorstands.permission.Permissions;
import me.m56738.easyarmorstands.platform.entity.PlatformPlayer;
import me.m56738.easyarmorstands.property.ImmutablePropertyContainer;
import me.m56738.easyarmorstands.property.type.PropertyTypeRegistryImpl;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ElementAccessChecker {
    private final EventDispatcher eventDispatcher;
    private final PropertyTypeRegistryImpl propertyTypeRegistry;

    public ElementAccessChecker(EventDispatcher eventDispatcher, PropertyTypeRegistryImpl propertyTypeRegistry) {
        this.eventDispatcher = eventDispatcher;
        this.propertyTypeRegistry = propertyTypeRegistry;
    }

    public boolean hasPropertyPermission(PlatformPlayer player, PropertyType<?> type) {
        return Permissions.canChange(player, propertyTypeRegistry.getDefinition(type));
    }

    public boolean canCreate(PlatformPlayer player, ElementType type, PropertyContainer properties) {
        if (!type.canSpawn(player)) {
            return false;
        }
        return eventDispatcher.dispatchCreateElement(player, type, ImmutablePropertyContainer.of(properties));
    }

    public boolean canDestroy(PlatformPlayer player, DestroyableElement element) {
        if (!element.canDestroy(player)) {
            return false;
        }
        return eventDispatcher.dispatchDestroyElement(player, element);
    }

    public boolean canEdit(PlatformPlayer player, EditableElement element) {
        if (!element.canEdit(player)) {
            return false;
        }
        return eventDispatcher.dispatchEditElement(player, element);
    }

    public boolean canDiscover(PlatformPlayer player, EditableElement element) {
        if (!element.canEdit(player)) {
            return false;
        }
        return eventDispatcher.dispatchDiscoverElement(player, element);
    }

    public <T> boolean canChangeProperty(PlatformPlayer player, Element element, Property<T> property, T value) {
        if (!element.isValid()) {
            return false;
        }
        return eventDispatcher.dispatchEditProperty(player, element, property, property.getValue(), value);
    }
}
